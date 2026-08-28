/*******************************************************************************
 *  Copyright (c) 2026 IBM Corporation.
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
package org.eclipse.jdt.debug.test.stepping;

import org.eclipse.core.commands.Command;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.core.runtime.ISafeRunnable;
import org.eclipse.debug.core.DebugEvent;
import org.eclipse.debug.core.DebugPlugin;
import org.eclipse.debug.core.model.ILineBreakpoint;
import org.eclipse.debug.internal.ui.DebugUIPlugin;
import org.eclipse.debug.ui.DebugUITools;
import org.eclipse.debug.ui.IDebugUIConstants;
import org.eclipse.jdt.core.IJavaProject;
import org.eclipse.jdt.debug.core.IJavaStackFrame;
import org.eclipse.jdt.debug.core.IJavaThread;
import org.eclipse.jdt.debug.testplugin.DebugElementKindEventWaiter;
import org.eclipse.jdt.debug.testplugin.DebugEventWaiter;
import org.eclipse.jdt.debug.tests.AbstractDebugTest;
import org.eclipse.jdt.debug.tests.TestUtil;
import org.eclipse.jdt.internal.debug.core.model.JDIThread;
import org.eclipse.ui.PlatformUI;
import org.eclipse.ui.commands.ICommandService;
import org.eclipse.ui.handlers.IHandlerService;

public class StepOutOfCodeBlockTests extends AbstractDebugTest {

	private static final String STEP_OUT_OF_CODE_BLOCK_COMMAND = "org.eclipse.jdt.debug.ui.commands.StepOutOfCodeBlock";
	private static final String TYPE_NAME = "StepOutCodeBlockPgm";

	@Override
	protected IJavaProject getProjectContext() {
		return get23Project();
	}

	private boolean fSavedSkipBreakpoints;

	public StepOutOfCodeBlockTests(String name) {
		super(name);
	}

	@Override
	protected void setUp() throws Exception {
		super.setUp();
		fSavedSkipBreakpoints = DebugUITools.getPreferenceStore().getBoolean(IDebugUIConstants.PREF_SKIP_BREAKPOINTS_DURING_RUN_TO_LINE);
		DebugUITools.getPreferenceStore().setValue(IDebugUIConstants.PREF_SKIP_BREAKPOINTS_DURING_RUN_TO_LINE, true);
	}

	@Override
	protected void tearDown() throws Exception {
		DebugUITools.getPreferenceStore().setValue(IDebugUIConstants.PREF_SKIP_BREAKPOINTS_DURING_RUN_TO_LINE, fSavedSkipBreakpoints);
		super.tearDown();
	}

	public void testStepOutOfWhileBlock() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(27, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 27, "Breakpoint not hit inside while body");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 31, "Wrong line after step-out of while block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfIfBlock() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(33, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 33, "Breakpoint not hit inside if body");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 41, "Wrong line after step-out of if block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfNestedIfBlock() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(35, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 35, "Breakpoint not hit inside nested if body");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 38, "Wrong line after step-out of nested if block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfForEachBlock() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(48, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 48, "Breakpoint not hit inside for-each body");
			runAndWaitForSuspendEvent(() -> jThread.stepOver());
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 51, "Wrong line after step-out of for-each block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfDoWhileBlock() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(53, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 53, "Breakpoint not hit inside do-while body");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 56, "Wrong line after step-out of do-while block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfTryBlock() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(58, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 58, "Breakpoint not hit inside try body");
			runAndWaitForSuspendEvent(() -> jThread.stepOver());
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 61, "Wrong line after step-out of try block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfCatchBlock() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(61, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 61, "Breakpoint not hit inside catch body");
			runAndWaitForSuspendEvent(() -> jThread.stepOver());
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 64, "Step-out of catch block must stop in finally");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfTrailingAnonymousBlock() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(69, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 69, "Breakpoint not hit inside trailing anonymous block");
			runAndWaitForSuspendEvent(() -> jThread.stepOver());
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 72, "Wrong line after step-out of trailing anonymous block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfSwitchRuleBody() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(75, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 75, "Breakpoint not hit inside switch rule body");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 82, "Wrong line after step-out of switch rule body");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfSwitchExpressionRuleBody() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(85, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 85, "Breakpoint not hit inside switch expression rule body");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 92, "Wrong line after step-out of switch expression rule body");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfIfBlockFollowedByLocalClass() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(95, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 95, "Breakpoint not hit inside if body before local class");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 101, "Wrong line after step-out of if block followed by local class");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfLoopLastInIfThenBranch() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(105, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 105, "Breakpoint not hit inside loop in if-then branch");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 110, "Step-out of loop ending an if-then branch must skip the else branch");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfLoopLastInTryBody() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(113, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 113, "Breakpoint not hit inside loop in try body");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 119, "Step-out of loop ending a try body must skip the catch block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfLoopLastInSwitchRule() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(123, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 123, "Breakpoint not hit inside loop in switch rule");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 130, "Step-out of loop ending a switch rule must skip the next rule");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfWhileBlockFollowedByLocalClass() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(133, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 133, "Breakpoint not hit inside while body before local class");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 139, "Step-out of while block must skip the following local class");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfSynchronizedBlockFollowedByLocalClass() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(141, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 141, "Breakpoint not hit inside synchronized body before local class");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 147, "Step-out of synchronized block must skip the following local class");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfForBlockFollowedByLocalClass() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(149, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 149, "Breakpoint not hit inside for body before local class");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 154, "Step-out of for block must skip the following local class");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfIfBlockFollowedByBlockWithLocalClass() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(156, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 156, "Breakpoint not hit inside if body before block with local class");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 163, "Step-out must skip a following block that only declares a local class");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfIfBlockFollowedByLabeledBlockWithLocalClass() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(165, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 165, "Breakpoint not hit inside if body before labeled block with local class");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 172, "Step-out must skip a following labeled block that only declares a local class");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfIfBlockFollowedByNestedBlocksWithLocalClass() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(174, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 174, "Breakpoint not hit inside if body before nested blocks with local class");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 186, "Step-out must skip nested blocks and a direct local class");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfBlockWithUnlabeledBreak() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(189, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 189, "Breakpoint not hit inside if body with break");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 194, "Step-out of block ending with break must land after enclosing loop");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfBlockWithLabeledBreak() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(198, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 198, "Breakpoint not hit inside if body with labeled break");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 204, "Step-out of block ending with labeled break must land after labeled outer loop");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfSwitchCaseWithBreak() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(207, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 207, "Breakpoint not hit inside switch case with break");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 212, "Step-out of switch case with break must land after switch statement");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfTryWithMultipleCatchesMatchingSecond() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(214, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 214, "Breakpoint not hit inside try block throwing IllegalArgumentException");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 219, "Step-out of try block must land inside matching catch clause");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfTryWithMultipleCatchesAndFinally() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(226, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 226, "Breakpoint not hit inside inner try block throwing IllegalStateException");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 231, "Step-out of try block with unmatched catch must land inside finally block");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfBlockWithContinueInFor() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(239, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 239, "Breakpoint not hit inside if body with continue in for");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 237, "Step-out of block with continue must target the for loop header");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfBlockWithContinueInDoWhile() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(249, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 249, "Breakpoint not hit inside if body with continue in do-while");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 253, "Step-out of block with continue must target the while condition line in do-while");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfTryWithSupertypeCatch() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(256, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 256, "Breakpoint not hit inside try block throwing FileNotFoundException");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 259, "Step-out of try block must target supertype IOException catch clause");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfCatchWithRethrow() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(267, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 267, "Breakpoint not hit inside catch block with rethrow");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 271, "Step-out of catch with rethrow must target outer catch clause");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfTryWithOneLineCatch() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(275, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 275, "Breakpoint not hit inside try block before one-line catch");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 277, "Step-out of try block must land on the statement of a one-line catch");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutOfBlockInsideLambda() throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(295, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, 295, "Breakpoint not hit inside if body in lambda");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, 297, "Step-out of block in lambda must land on next statement in lambda");
		} finally {
			cleanUp(bp, thread);
		}
	}

	public void testStepOutTryWithFinally() throws Exception {
		assertStepOutLandsAt(344, 346, "Step-out of try block must stop in finally");
	}

	public void testStepOutEmptyCatch() throws Exception {
		assertStepOutLandsAt(353, 359, "Empty catch must not leak into the next catch");
	}

	public void testStepOutThrownError() throws Exception {
		assertStepOutLandsAt(364, 369, "catch (Exception) does not handle an Error");
	}

	public void testStepOutLocalClassInSiblingBlock() throws Exception {
		assertStepOutLandsAt(375, 383, "Local class body must not be the target");
	}

	public void testStepOutCustomRuntimeException() throws Exception {
		assertStepOutLandsAt(393, 396, "Subclass must match catch of its supertype");
	}

	public void testStepOutCatchWithFinally() throws Exception {
		assertStepOutLandsAt(404, 406, "Step-out of catch must stop in finally");
	}

	public void testStepOutSwitchCaseReturn() throws Exception {
		assertStepOutLandsAt(413, 313, "Return in the active case: step return");
	}

	public void testStepOutSwitchColonBlockSuccessor() throws Exception {
		assertStepOutLandsAt(422, 424, "Statement after a block in a colon-style case");
	}

	public void testStepOutSwitchLabeledBreak() throws Exception {
		assertStepOutLandsAt(433, 438, "Labeled break out of a switch to an outer loop");
	}

	public void testStepOutLabeledBlockAlreadyExecuted() throws Exception {
		assertStepOutLandsAt(447, 449, "Exit scan starts at the suspended statement");
	}

	public void testStepOutForHeaderUpdater() throws Exception {
		assertStepOutLandsAt(457, 455, "Continue in a multi-line for header targets the updater");
	}

	public void testStepOutLoopBodyEndingInContinue() throws Exception {
		assertStepOutLandsAt(466, 469, "Stepping out of a loop body must leave the loop");
	}

	public void testStepOutTrailingIfInWhile() throws Exception {
		assertStepOutLandsAt(477, 474, "Trailing if in a loop continues with the next iteration");
	}

	public void testStepOutInfiniteLoopTrailingIf() throws Exception {
		assertStepOutLandsAt(491, 486, "Loop without condition code continues at its body");
	}

	public void testStepOutLocalClassInCatch() throws Exception {
		assertStepOutLandsAt(498, 506, "Local class in a catch block is not executed");
	}

	private void assertStepOutLandsAt(int breakpointLine, int expectedLine, String message) throws Exception {
		ILineBreakpoint bp = createLineBreakpoint(breakpointLine, TYPE_NAME);
		IJavaThread thread = null;
		try {
			thread = launchToLineBreakpoint(TYPE_NAME, bp);
			JDIThread jThread = (JDIThread) thread;
			assertSuspendedAt(jThread, breakpointLine, "Breakpoint not hit");
			runAndWaitForSuspendEvent(this::stepOutOfTheCodeBlock);
			assertSuspendedAt(jThread, expectedLine, message);
		} finally {
			cleanUp(bp, thread);
		}
	}

	private void assertSuspendedAt(JDIThread jThread, int expectedLine, String message) throws Exception {
		assertTrue("Thread did not suspend", jThread.isSuspended());
		IJavaStackFrame frame = (IJavaStackFrame) jThread.getTopStackFrame();
		assertEquals(message, expectedLine, frame.getLineNumber());
	}

	private void runAndWaitForSuspendEvent(ISafeRunnable runnable) throws Exception {
		DebugEventWaiter waiter = new DebugElementKindEventWaiter(DebugEvent.SUSPEND, IJavaThread.class);
		runnable.run();
		Object event = waiter.waitForEvent();
		assertNotNull("Timed out waiting for SUSPEND event after " + runnable, event);
		TestUtil.waitForJobs(getName(), 100, DEFAULT_TIMEOUT);
	}

	private void stepOutOfTheCodeBlock() throws Exception {
		waitUntilCommandEnabled(STEP_OUT_OF_CODE_BLOCK_COMMAND);
		DebugUIPlugin.getStandardDisplay().syncExec(() -> {
			IHandlerService hs = PlatformUI.getWorkbench().getService(IHandlerService.class);
			try {
				hs.executeCommand(STEP_OUT_OF_CODE_BLOCK_COMMAND, null);
			} catch (Exception e) {
				DebugPlugin.log(e);
				fail("StepOutOfCodeBlock command execution failed: " + e);
			}
		});
	}

	private void waitUntilCommandEnabled(String commandId) throws Exception {
		ICommandService commandService = PlatformUI.getWorkbench().getService(ICommandService.class);
		Command command = commandService.getCommand(commandId);
		long end = System.currentTimeMillis() + DEFAULT_TIMEOUT;
		boolean[] enabled = new boolean[1];
		do {
			TestUtil.waitForJobs(getName(), 50, 200);
			DebugUIPlugin.getStandardDisplay().syncExec(() -> enabled[0] = command.isEnabled());
			if (enabled[0]) {
				return;
			}
			Thread.sleep(50);
		} while (System.currentTimeMillis() < end);
		fail("Command " + commandId + " never became enabled within " + DEFAULT_TIMEOUT + "ms");
	}

	private void cleanUp(ILineBreakpoint bp, IJavaThread thread) throws CoreException {
		bp.delete();
		terminateAndRemove(thread);
		removeAllBreakpoints();
	}

	@Override
	protected boolean enableUIEventLoopProcessingInWaiter() {
		return false;
	}
}