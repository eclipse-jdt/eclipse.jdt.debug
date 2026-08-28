/*******************************************************************************
 *  Copyright (c) 2026 IBM Corporation and others.
 *
 *  This program and the accompanying materials
 *  are made available under the terms of the Eclipse Public License 2.0
 *  which accompanies this distribution, and is available at
 *  https://www.eclipse.org/legal/epl-2.0/
 *
 *  SPDX-License-Identifier: EPL-2.0
 *
 *  Contributors:
 *     IBM Corporation - initial API and implementation
 *******************************************************************************/
package org.eclipse.jdt.internal.debug.ui.actions;

import java.util.List;

import org.eclipse.jdt.core.ITypeRoot;
import org.eclipse.jdt.core.dom.AST;
import org.eclipse.jdt.core.dom.ASTNode;
import org.eclipse.jdt.core.dom.ASTParser;
import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.AbstractTypeDeclaration;
import org.eclipse.jdt.core.dom.AnonymousClassDeclaration;
import org.eclipse.jdt.core.dom.Block;
import org.eclipse.jdt.core.dom.BooleanLiteral;
import org.eclipse.jdt.core.dom.BreakStatement;
import org.eclipse.jdt.core.dom.CatchClause;
import org.eclipse.jdt.core.dom.ClassInstanceCreation;
import org.eclipse.jdt.core.dom.CompilationUnit;
import org.eclipse.jdt.core.dom.ContinueStatement;
import org.eclipse.jdt.core.dom.DoStatement;
import org.eclipse.jdt.core.dom.EnhancedForStatement;
import org.eclipse.jdt.core.dom.Expression;
import org.eclipse.jdt.core.dom.ForStatement;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.IfStatement;
import org.eclipse.jdt.core.dom.Initializer;
import org.eclipse.jdt.core.dom.LabeledStatement;
import org.eclipse.jdt.core.dom.LambdaExpression;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.NodeFinder;
import org.eclipse.jdt.core.dom.ReturnStatement;
import org.eclipse.jdt.core.dom.SimpleName;
import org.eclipse.jdt.core.dom.Statement;
import org.eclipse.jdt.core.dom.SwitchCase;
import org.eclipse.jdt.core.dom.SwitchExpression;
import org.eclipse.jdt.core.dom.SwitchStatement;
import org.eclipse.jdt.core.dom.SynchronizedStatement;
import org.eclipse.jdt.core.dom.ThrowStatement;
import org.eclipse.jdt.core.dom.TryStatement;
import org.eclipse.jdt.core.dom.Type;
import org.eclipse.jdt.core.dom.TypeDeclarationStatement;
import org.eclipse.jdt.core.dom.UnionType;
import org.eclipse.jdt.core.dom.WhileStatement;
import org.eclipse.jdt.internal.debug.core.breakpoints.ValidBreakpointLocationLocator;
import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.IRegion;

/**
 * Step out of code block adapter for the Java debugger.
 */
public class StepOutOfCodeBlockAdapter extends RunToLineAdapter {

	private final int lineNumber;

	private boolean noTargetLine;

	private final ITypeRoot typeRoot;

	public StepOutOfCodeBlockAdapter(int lineNumber, ITypeRoot typeRoot) {
		this.lineNumber = lineNumber;
		this.typeRoot = typeRoot;
	}

	@Override
	protected int computeTargetLine(CompilationUnit compilationUnit, IDocument document, int lineNumber) {
		// Type bindings are needed to match thrown exceptions against catch clauses
		CompilationUnit unit = compilationUnit;
		if (typeRoot != null) {
			ASTParser parser = ASTParser.newParser(AST.getJLSLatest());
			parser.setSource(typeRoot);
			parser.setResolveBindings(true);
			unit = (CompilationUnit) parser.createAST(null);
		}
		int target = getLineAfterEnclosingBlockStatic(unit, document, this.lineNumber);
		noTargetLine = target < 1;
		return target;
	}

	/**
	 * Returns whether the last run-to-line attempt found no enclosing code block to step out of.
	 *
	 * @return <code>true</code> if no target line could be computed
	 */
	public boolean hasNoTargetLine() {
		return noTargetLine;
	}

	/**
	 * Finds the first valid executable line after the enclosing block of the given line.
	 *
	 * @param compilationUnit compilation unit AST
	 * @param document source document
	 * @param targetLine current line number
	 * @return target line number, or <code>-1</code> if none found
	 */
	public static int getLineAfterEnclosingBlockStatic(CompilationUnit compilationUnit, IDocument document, int targetLine) {
		int targetOffset = -1;
		try {
			IRegion region = document.getLineInformation(targetLine - 1);
			targetOffset = region.getOffset();
		} catch (BadLocationException e) {
			return -1;
		}

		ASTNode node = NodeFinder.perform(compilationUnit, targetOffset, 1);
		if (node == null) {
			return -1;
		}

		while (node != null) {
			if (node instanceof MethodDeclaration || node instanceof Initializer || node instanceof LambdaExpression) {
				return -1;
			}
			if (node instanceof AbstractTypeDeclaration || node instanceof AnonymousClassDeclaration) {
				return -1;
			}
			if (node instanceof SwitchStatement switchStmt) {
				int enclosingEndLine = getEnclosingMethodOrInitializerEndLine(switchStmt, compilationUnit);
				int totalLines = document.getNumberOfLines();
				ASTNode exit = findUnconditionalExit(switchStmt.statements(), targetOffset, true, compilationUnit, enclosingEndLine, totalLines);
				if (exit != null) {
					return getExitTargetLine(exit, compilationUnit, enclosingEndLine, totalLines);
				}
				return lineAfter(switchStmt, compilationUnit, enclosingEndLine, totalLines);
			}
			if (node instanceof Block block) {
				ASTNode parent = block.getParent();
				if (parent instanceof MethodDeclaration || parent instanceof Initializer || parent instanceof LambdaExpression) {
					return -1;
				}
				int enclosingEndLine = getEnclosingMethodOrInitializerEndLine(block, compilationUnit);
				int totalLines = document.getNumberOfLines();
				ASTNode exit = findUnconditionalExit(block.statements(), targetOffset, false, compilationUnit, enclosingEndLine, totalLines);
				// a continue at the end of a loop body leaves the loop when stepping out of that body
				boolean endsLoopBody = exit instanceof ContinueStatement cs && getContinueTarget(cs) != null
						&& getLoopBody(getContinueTarget(cs)) == block;
				if (exit != null && !endsLoopBody) {
					return getExitTargetLine(exit, compilationUnit, enclosingEndLine, totalLines);
				}
				// a try body is passed as the block itself, so that its finally block is not skipped
				if (parent instanceof IfStatement || parent instanceof ForStatement || parent instanceof EnhancedForStatement
						|| parent instanceof WhileStatement || parent instanceof DoStatement || parent instanceof CatchClause
						|| parent instanceof SynchronizedStatement || parent instanceof LabeledStatement) {
					return lineAfter(parent, compilationUnit, enclosingEndLine, totalLines);
				}
				return lineAfter(block, compilationUnit, enclosingEndLine, totalLines);
			}
			node = node.getParent();
		}
		return -1;
	}

	/**
	 * Returns the valid breakpoint location for the given line.
	 *
	 * @param compilationUnit compilation unit AST
	 * @param line line number
	 * @return valid line number, or <code>-1</code>
	 */
	private static int getValidLineLocation(CompilationUnit compilationUnit, int line) {
		ValidBreakpointLocationLocator locator = new ValidBreakpointLocationLocator(compilationUnit, line, false, false);
		compilationUnit.accept(locator);
		return locator.getLineLocation();
	}

	/**
	 * Returns the end line of the enclosing method, initializer, or lambda expression.
	 *
	 * @param node starting AST node
	 * @param compilationUnit compilation unit AST
	 * @return end line number, or <code>-1</code>
	 */
	private static int getEnclosingMethodOrInitializerEndLine(ASTNode node, CompilationUnit compilationUnit) {
		ASTNode current = node;
		while (current != null) {
			if (current instanceof MethodDeclaration || current instanceof Initializer || current instanceof LambdaExpression) {
				int endOffset = current.getStartPosition() + current.getLength() - 1;
				return compilationUnit.getLineNumber(endOffset);
			}
			current = current.getParent();
		}
		return -1;
	}

	/**
	 * Finds an unconditional exit (break, continue, return, throw) in the statements which execute after the given offset.
	 *
	 * @param statements
	 *            statements of a block or of a switch
	 * @param offset
	 *            offset of the suspended line, or <code>-1</code> to scan all statements
	 * @param switchBody
	 *            <code>true</code> if the statements are those of a switch, where arrow-style rules end the scan
	 * @return the exit statement, an {@link IfStatement} if its branches lead to different places, or <code>null</code>
	 */
	private static ASTNode findUnconditionalExit(List<?> statements, int offset, boolean switchBody, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		int startIndex = 0;
		if (offset >= 0) {
			// the suspended statement is the first one that does not end before the suspended line
			startIndex = statements.size();
			for (int i = 0; i < statements.size(); i++) {
				ASTNode stmt = (ASTNode) statements.get(i);
				if (stmt.getStartPosition() + stmt.getLength() > offset) {
					startIndex = i;
					break;
				}
			}
		}
		for (int i = startIndex; i < statements.size(); i++) {
			ASTNode stmt = (ASTNode) statements.get(i);
			if (stmt instanceof SwitchCase sc) {
				if (switchBody && sc.isSwitchLabeledRule() && i > startIndex) {
					return null; // the next rule is not executed after this one
				}
				continue;
			}
			ASTNode exit = getUnconditionalExit(stmt, (i == startIndex ? offset : -1), compilationUnit, enclosingEndLine, totalLines);
			if (exit != null) {
				return exit;
			}
		}
		return null;
	}

	/**
	 * Returns the unconditional exit statement within the node, if any.
	 *
	 * @return the exit statement, an {@link IfStatement} if its branches lead to different places, or <code>null</code>
	 */
	private static ASTNode getUnconditionalExit(ASTNode node, int offset, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		if (node instanceof BreakStatement || node instanceof ContinueStatement || node instanceof ReturnStatement || node instanceof ThrowStatement) {
			return node;
		}
		if (node instanceof Block b) {
			return findUnconditionalExit(b.statements(), offset, false, compilationUnit, enclosingEndLine, totalLines);
		}
		if (node instanceof LabeledStatement ls) {
			return getUnconditionalExit(ls.getBody(), offset, compilationUnit, enclosingEndLine, totalLines);
		}
		if (node instanceof SynchronizedStatement ss) {
			return getUnconditionalExit(ss.getBody(), offset, compilationUnit, enclosingEndLine, totalLines);
		}
		if (node instanceof IfStatement is) {
			Statement thenStmt = is.getThenStatement();
			Statement elseStmt = is.getElseStatement();
			if (offset >= 0 && contains(thenStmt, offset)) {
				return getUnconditionalExit(thenStmt, offset, compilationUnit, enclosingEndLine, totalLines);
			}
			if (offset >= 0 && elseStmt != null && contains(elseStmt, offset)) {
				return getUnconditionalExit(elseStmt, offset, compilationUnit, enclosingEndLine, totalLines);
			}
			if (elseStmt != null) {
				ASTNode thenExit = getUnconditionalExit(thenStmt, -1, compilationUnit, enclosingEndLine, totalLines);
				ASTNode elseExit = getUnconditionalExit(elseStmt, -1, compilationUnit, enclosingEndLine, totalLines);
				if (thenExit != null && elseExit != null) {
					// the branch taken at runtime is unknown, so both have to lead to the same line
					boolean same = !(thenExit instanceof IfStatement) && !(elseExit instanceof IfStatement)
							&& getExitTargetLine(thenExit, compilationUnit, enclosingEndLine, totalLines) == getExitTargetLine(elseExit, compilationUnit, enclosingEndLine, totalLines);
					return same ? thenExit : is;
				}
			}
		}
		return null;
	}

	/**
	 * Returns the line where execution arrives through the given exit statement, or <code>-1</code> if it cannot be determined.
	 */
	private static int getExitTargetLine(ASTNode exit, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		if (exit instanceof ThrowStatement ts) {
			return getThrowTargetLine(ts, compilationUnit, enclosingEndLine, totalLines);
		}
		ASTNode target = null;
		if (exit instanceof BreakStatement bs) {
			target = getBreakTarget(bs);
		} else if (exit instanceof ContinueStatement cs) {
			target = getContinueTarget(cs);
		} else if (!(exit instanceof ReturnStatement)) {
			return -1;
		}
		// a finally block between the exit and its target runs first
		for (ASTNode child = exit; child != null && child != target; child = child.getParent()) {
			if (child.getParent() instanceof TryStatement t && child != t.getFinally() && hasStatements(t.getFinally())) {
				return lineInBlock(t.getFinally(), compilationUnit, enclosingEndLine, totalLines);
			}
			if (child instanceof LambdaExpression || child instanceof MethodDeclaration) {
				break;
			}
		}
		if (target == null) {
			return -1;
		}
		if (exit instanceof ContinueStatement cs) {
			return getContinueTargetLine(cs, compilationUnit, enclosingEndLine, totalLines);
		}
		return lineAfter(target, compilationUnit, enclosingEndLine, totalLines);
	}

	/**
	 * Returns the line reached when the given node completes normally.
	 */
	private static int lineAfter(ASTNode node, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		ASTNode current = getContinuationNode(node);
		if (current.getParent() instanceof TryStatement t && current != t.getFinally() && hasStatements(t.getFinally())) {
			int finallyLine = lineInBlock(t.getFinally(), compilationUnit, enclosingEndLine, totalLines);
			return finallyLine > 0 ? finallyLine : lineAfter(t, compilationUnit, enclosingEndLine, totalLines);
		}
		ASTNode loop = current.getParent();
		if (loop != null && getLoopBody(loop) == current) {
			// completing the body of a loop continues with its next iteration
			return getNextIterationLine(loop, compilationUnit, enclosingEndLine, totalLines);
		}
		return validLineFinder(current, compilationUnit, enclosingEndLine, totalLines);
	}

	private static Statement getLoopBody(ASTNode loop) {
		if (loop instanceof ForStatement f) {
			return f.getBody();
		}
		if (loop instanceof EnhancedForStatement ef) {
			return ef.getBody();
		}
		if (loop instanceof WhileStatement w) {
			return w.getBody();
		}
		if (loop instanceof DoStatement d) {
			return d.getBody();
		}
		return null;
	}

	/**
	 * Returns the line of the first code executed when the given loop starts its next iteration: the updater, the condition, or the body if the loop
	 * has no code in its header.
	 */
	private static int getNextIterationLine(ASTNode loop, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		ASTNode next = null;
		Expression condition = null;
		if (loop instanceof ForStatement f) {
			condition = f.getExpression();
			next = f.updaters().isEmpty() ? null : (ASTNode) f.updaters().get(0);
		} else if (loop instanceof WhileStatement w) {
			condition = w.getExpression();
		} else if (loop instanceof DoStatement d) {
			condition = d.getExpression();
		} else {
			next = loop; // the header of an enhanced for
		}
		if (next == null && condition != null && !isConstantTrue(condition)) {
			next = condition;
		}
		if (next == null) {
			Statement body = getLoopBody(loop);
			next = body instanceof Block b && !b.statements().isEmpty() ? (ASTNode) b.statements().get(0) : body;
		}
		int validLine = getValidLineLocation(compilationUnit, compilationUnit.getLineNumber(next.getStartPosition()));
		return validLine > 0 && validLine <= enclosingEndLine ? Math.min(validLine, totalLines) : -1;
	}

	private static boolean isConstantTrue(Expression condition) {
		return condition instanceof BooleanLiteral b ? b.booleanValue() : Boolean.TRUE.equals(condition.resolveConstantExpressionValue());
	}

	private static boolean hasStatements(Block block) {
		return block != null && !block.statements().isEmpty();
	}

	/**
	 * Returns the first executable line of a non-empty block, or <code>-1</code> if there is none inside the block.
	 */
	private static int lineInBlock(Block block, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		int first = compilationUnit.getLineNumber(((ASTNode) block.statements().get(0)).getStartPosition());
		int blockEnd = compilationUnit.getLineNumber(block.getStartPosition() + block.getLength() - 1);
		int validLine = getValidLineLocation(compilationUnit, first);
		while (validLine >= first && validLine <= blockEnd && validLine <= enclosingEndLine) {
			int typeEndLine = getLaterLocalTypeEndLine(compilationUnit, block.getStartPosition(), validLine);
			if (typeEndLine < 1) {
				return Math.min(validLine, totalLines);
			}
			first = typeEndLine + 1; // declaring a local type does not execute its body
			validLine = getValidLineLocation(compilationUnit, first);
		}
		return -1;
	}

	private static boolean contains(ASTNode node, int offset) {
		return node.getStartPosition() <= offset && offset < node.getStartPosition() + node.getLength();
	}

	/**
	 * Resolves the target statement for a break statement.
	 *
	 * @param breakStatement break statement
	 * @return target loop, switch, or labeled statement, or <code>null</code>
	 */
	private static ASTNode getBreakTarget(BreakStatement breakStatement) {
		SimpleName label = breakStatement.getLabel();
		ASTNode current = breakStatement.getParent();
		if (label == null) {
			while (current != null) {
				if (current instanceof ForStatement || current instanceof EnhancedForStatement
						|| current instanceof WhileStatement || current instanceof DoStatement
						|| current instanceof SwitchStatement) {
					return current;
				}
				if (current instanceof MethodDeclaration || current instanceof Initializer || current instanceof LambdaExpression) {
					return null;
				}
				current = current.getParent();
			}
		} else {
			String labelName = label.getIdentifier();
			while (current != null) {
				if (current instanceof LabeledStatement ls && ls.getLabel().getIdentifier().equals(labelName)) {
					return ls;
				}
				if (current instanceof MethodDeclaration || current instanceof Initializer || current instanceof LambdaExpression) {
					return null;
				}
				current = current.getParent();
			}
		}
		return null;
	}

	/**
	 * Resolves the target loop statement for a continue statement.
	 *
	 * @param continueStatement continue statement
	 * @return target loop statement, or <code>null</code>
	 */
	private static ASTNode getContinueTarget(ContinueStatement continueStatement) {
		SimpleName label = continueStatement.getLabel();
		ASTNode current = continueStatement.getParent();
		if (label == null) {
			while (current != null) {
				if (current instanceof ForStatement || current instanceof EnhancedForStatement
						|| current instanceof WhileStatement || current instanceof DoStatement) {
					return current;
				}
				if (current instanceof MethodDeclaration || current instanceof Initializer || current instanceof LambdaExpression) {
					return null;
				}
				current = current.getParent();
			}
		} else {
			String labelName = label.getIdentifier();
			while (current != null) {
				if (current instanceof LabeledStatement ls && ls.getLabel().getIdentifier().equals(labelName)) {
					ASTNode body = ls.getBody();
					while (body instanceof LabeledStatement inner) {
						body = inner.getBody();
					}
					if (body instanceof ForStatement || body instanceof EnhancedForStatement
							|| body instanceof WhileStatement || body instanceof DoStatement) {
						return body;
					}
					return ls;
				}
				if (current instanceof MethodDeclaration || current instanceof Initializer || current instanceof LambdaExpression) {
					return null;
				}
				current = current.getParent();
			}
		}
		return null;
	}

	/**
	 * Computes the target line for a continue statement.
	 *
	 * @param continueStatement continue statement
	 * @param compilationUnit compilation unit AST
	 * @param enclosingEndLine end line of the enclosing method or initializer
	 * @param totalLines total number of lines in document
	 * @return target line number, or <code>-1</code>
	 */
	private static int getContinueTargetLine(ContinueStatement continueStatement, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		ASTNode target = getContinueTarget(continueStatement);
		if (target == null) {
			return -1;
		}
		return getNextIterationLine(target, compilationUnit, enclosingEndLine, totalLines);
	}

	/**
	 * Computes the target catch or finally line for a throw statement.
	 *
	 * @param throwStatement throw statement
	 * @param compilationUnit compilation unit AST
	 * @param enclosingEndLine end line of the enclosing method or initializer
	 * @param totalLines total number of lines in document
	 * @return target line number, or <code>-1</code>
	 */
	private static int getThrowTargetLine(ThrowStatement throwStatement, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		ASTNode child = throwStatement;
		for (ASTNode current = child.getParent(); current != null; child = current, current = current.getParent()) {
			if (current instanceof TryStatement tryStmt) {
				if (child == tryStmt.getBody()) {
					for (Object clause : tryStmt.catchClauses()) {
						CatchClause catchClause = (CatchClause) clause;
						Boolean catches = catches(catchClause.getException().getType(), throwStatement.getExpression());
						if (catches == null) {
							return -1; // cannot tell which handler runs
						}
						if (catches) {
							if (hasStatements(catchClause.getBody())) {
								return lineInBlock(catchClause.getBody(), compilationUnit, enclosingEndLine, totalLines);
							}
							return lineAfter(catchClause, compilationUnit, enclosingEndLine, totalLines);
						}
					}
				}
				if (child != tryStmt.getFinally() && hasStatements(tryStmt.getFinally())) {
					return lineInBlock(tryStmt.getFinally(), compilationUnit, enclosingEndLine, totalLines);
				}
			}
			if (current instanceof MethodDeclaration || current instanceof Initializer || current instanceof LambdaExpression) {
				break;
			}
		}
		return -1;
	}

	/**
	 * Returns whether a catch clause of the given type handles the thrown expression.
	 *
	 * @return <code>null</code> if this cannot be established statically
	 */
	private static Boolean catches(Type catchType, Expression thrown) {
		ITypeBinding thrownBinding = thrown.resolveTypeBinding();
		if (thrownBinding == null || thrownBinding.isNullType()) {
			return null;
		}
		// the runtime type is exact only for "throw new ..."
		boolean exact = thrown instanceof ClassInstanceCreation;
		List<?> types = catchType instanceof UnionType union ? union.types() : List.of(catchType);
		boolean mightCatch = false;
		for (Object type : types) {
			ITypeBinding catchBinding = ((Type) type).resolveBinding();
			if (catchBinding == null) {
				return null;
			}
			if (thrownBinding.isAssignmentCompatible(catchBinding)) {
				return Boolean.TRUE;
			}
			mightCatch |= !exact && catchBinding.isAssignmentCompatible(thrownBinding);
		}
		return mightCatch ? null : Boolean.FALSE;
	}

	/**
	 * Returns the outermost statement node to continue after, taking into account nested control flow.
	 *
	 * @param node starting AST node
	 * @return continuation AST node
	 */
	private static ASTNode getContinuationNode(ASTNode node) {
		ASTNode current = node;
		while (true) {
			ASTNode parent = current.getParent();
			if (parent instanceof TryStatement t && current != t.getFinally() && hasStatements(t.getFinally())) {
				return current;
			}
			if (getLoopBody(parent) == current) {
				return current; // the next iteration of the loop follows
			}
			if (parent instanceof Block b) {
				List<?> statements = b.statements();
				if (statements.isEmpty() || statements.get(statements.size() - 1) != current) {
					return current;
				}
				ASTNode owner = b.getParent();
				if (owner instanceof MethodDeclaration || owner instanceof Initializer || owner instanceof LambdaExpression) {
					return current;
				}
			} else if (parent instanceof SwitchStatement ss) {
				if (!hasNoReachableSuccessor(ss.statements(), current)) {
					return current;
				}
			} else if (parent instanceof SwitchExpression se) {
				if (!hasNoReachableSuccessor(se.statements(), current)) {
					return current;
				}
			} else if (!(parent instanceof IfStatement || parent instanceof TryStatement || parent instanceof CatchClause
					|| parent instanceof ForStatement || parent instanceof EnhancedForStatement || parent instanceof WhileStatement
					|| parent instanceof DoStatement || parent instanceof LabeledStatement || parent instanceof SynchronizedStatement)) {
				return current;
			}
			current = parent;
		}
	}

	/**
	 * Checks if the node in a switch body has no reachable successor statements before exiting the switch.
	 *
	 * @param statements switch body statements
	 * @param node statement node
	 * @return <code>true</code> if no fallthrough or further statements exist
	 */
	private static boolean hasNoReachableSuccessor(List<?> statements, ASTNode node) {
		int index = statements.indexOf(node);
		if (index < 0) {
			return false;
		}
		if (index > 0 && statements.get(index - 1) instanceof SwitchCase sc && sc.isSwitchLabeledRule()) {
			return true; // the body of an arrow-style rule does not fall through
		}
		return index == statements.size() - 1;
	}

	/**
	 * Finds the first executable line location following the given node.
	 *
	 * @param current AST node
	 * @param compilationUnit compilation unit AST
	 * @param enclosingEndLine end line of the enclosing method or initializer
	 * @param totalLines total number of lines in document
	 * @return valid line number, or <code>-1</code>
	 */
	private static int validLineFinder(ASTNode current, CompilationUnit compilationUnit, int enclosingEndLine, int totalLines) {
		int endPosition = current.getStartPosition() + current.getLength() - 1;
		int endLine = compilationUnit.getLineNumber(endPosition);


		for (int line = endLine + 1; line <= enclosingEndLine && line <= totalLines; line++) {
			int validLine = getValidLineLocation(compilationUnit, line);
			if (validLine >= line && validLine <= enclosingEndLine) {
				int typeEndLine = getLaterLocalTypeEndLine(compilationUnit, endPosition, validLine);
				if (typeEndLine > 0) {
					line = typeEndLine; // declaring a local type does not execute its body
					continue;
				}
				return Math.min(validLine, totalLines);
			}
		}
		return -1;
	}

	/**
	 * Returns the end line of a local type declared after the given position which contains the line, or <code>-1</code>.
	 */
	private static int getLaterLocalTypeEndLine(CompilationUnit compilationUnit, int position, int line) {
		int[] result = { -1 };
		compilationUnit.accept(new ASTVisitor() {
			@Override
			public boolean visit(TypeDeclarationStatement node) {
				int start = node.getStartPosition();
				int endLine = compilationUnit.getLineNumber(start + node.getLength() - 1);
				if (start > position && compilationUnit.getLineNumber(start) <= line && line <= endLine) {
					result[0] = endLine;
					return false;
				}
				return true;
			}
		});
		return result[0];
	}
}