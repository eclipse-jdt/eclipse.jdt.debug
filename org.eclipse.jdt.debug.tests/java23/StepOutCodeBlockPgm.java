/*******************************************************************************
 * Copyright (c) 2026 IBM Corporation.
 *
 * This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License 2.0
 * which accompanies this distribution, and is available at
 * https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 *******************************************************************************/
public class StepOutCodeBlockPgm {
	
	public static void main(String[] args) {
		callMe();
	}

	private static void callMe() { 
		StepOutCodeBlockPgm t = new StepOutCodeBlockPgm();
		t.lotOfLambdas();
		StepOutCodeBlockPgm t1 = null;
		while (t1==null)
		{
			t.lotOfLambdas();
			t.lotOfLambdas();
			t.lotOfLambdas();
			t1= new StepOutCodeBlockPgm();
		}
		int[] sr = {1,2,3};
		if(sr.length == 3) {
			t.lotOfLambdas();
			if(sr.length == 3) {
				t.lotOfLambdas();
				t.lotOfLambdas();
			}
			t.lotOfLambdas();
			t.lotOfLambdas();
		} 
		t.lotOfLambdas();
		{
			t.lotOfLambdas();
			t.lotOfLambdas();
		}
		t.lotOfLambdas();
		for(int a : sr) {
			System.out.println(a);
			t.lotOfLambdas();
		}
		System.out.print("done");
		do {
			t.lotOfLambdas();
			t.lotOfLambdas();
		} while (sr.length == 1);
		System.out.print("done");
		try {
			t.lotOfLambdas();
			throw new NullPointerException();
		} catch(NullPointerException e) {
			t.lotOfLambdas();
			t.lotOfLambdas();
		} finally {
			t.lotOfLambdas();
			t.lotOfLambdas();
		}
		System.out.print("done");
		{
			t.lotOfLambdas();
			t.lotOfLambdas();
		}
		int sv = 1;
		switch (sv) {
			case 1 -> {
				t.lotOfLambdas();
				t.lotOfLambdas();
			}
			default -> {
				t.lotOfLambdas();
			}
		}
		System.out.print("done");
		int se = (int) switch (sv) {
			case 1 -> {
				t.lotOfLambdas();
				yield 1;
			}
			default -> {
				yield 0;
			}
		};
		System.out.print("done");
		int lc = 0;
		if (lc == 0) {
			t.lotOfLambdas();
			t.lotOfLambdas();
		}
		class Local {
			void run() { t.lotOfLambdas(); }
		}
		System.out.print("done");
		new Local().run();
		if (lc == 0) {
			for (int i = 0; i < 1; i++) {
				t.lotOfLambdas();
			}
		} else {
			t.lotOfLambdas();
		}
		System.out.print("done");
		try {
			while (lc == 0) {
				t.lotOfLambdas();
				lc++;
			}
		} catch (RuntimeException e) {
			t.lotOfLambdas();
		}
		System.out.print("done");
		switch (sv) {
			case 1 -> {
				for (int i = 0; i < 1; i++) {
					t.lotOfLambdas();
				}
			}
			default -> {
				t.lotOfLambdas();
			}
		}
		System.out.print("done");
		int wc = 0;
		while (wc < 1) {
			t.lotOfLambdas();
			wc++;
		}
		class LocalW {
			void run() { t.lotOfLambdas(); }
		}
		System.out.print("done");
		synchronized (t) {
			t.lotOfLambdas();
			t.lotOfLambdas();
		}
		class LocalS {
			void run() { t.lotOfLambdas(); }
		}
		System.out.print("done");
		for (int k = 0; k < 1; k++) {
			t.lotOfLambdas();
		}
		class LocalF {
			void run() { t.lotOfLambdas(); }
		}
		System.out.print("done");
		if (sr.length == 3) {
			t.lotOfLambdas();
		}
		{
			class LocalB {
				void run() { t.lotOfLambdas(); }
			}
		}
		System.out.print("done");
		if (sr.length == 3) {
			t.lotOfLambdas();
		}
		lbl: {
			class LocalLb {
				void run() { t.lotOfLambdas(); }
			}
		}
		System.out.print("done");
		if (sr.length == 3) {
			t.lotOfLambdas();
		}
		{
			{
				class LocalN {
					void run() { t.lotOfLambdas(); }
				}
			}
		}
		class LocalD {
			void run() { t.lotOfLambdas(); }
		}
		System.out.print("done");
		for (int i = 0; i < 3; i++) {
			if (i == 0) {
				t.lotOfLambdas();
				break;
			}
			t.lotOfLambdas();
		}
		System.out.print("done");
		outerLoop: for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				if (j == 0) {
					t.lotOfLambdas();
					break outerLoop;
				}
				t.lotOfLambdas();
			}
		}
		System.out.print("done");
		switch (sv) {
			case 1:
				t.lotOfLambdas();
				break;
			default:
				t.lotOfLambdas();
		}
		System.out.print("done");
		try {
			t.lotOfLambdas();
			throw new IllegalArgumentException();
		} catch (NullPointerException e) {
			t.lotOfLambdas();
		} catch (IllegalArgumentException e) {
			t.lotOfLambdas();
		} catch (Exception e) {
			t.lotOfLambdas();
		}
		System.out.print("done");
		try {
			try {
				t.lotOfLambdas();
				throw new IllegalStateException();
			} catch (NullPointerException e) {
				t.lotOfLambdas();
			} finally {
				t.lotOfLambdas();
			}
		} catch (IllegalStateException e) {
			t.lotOfLambdas();
		}
		System.out.print("done");
		for (int i = 0; i < 2; i++) {
			if (i == 0) {
				t.lotOfLambdas();
				continue;
			}
			t.lotOfLambdas();
		}
		System.out.print("done");
		int dw = 0;
		do {
			if (dw == 0) {
				dw++;
				t.lotOfLambdas();
				continue;
			}
			t.lotOfLambdas();
		} while (dw < 1);
		System.out.print("done");
		try {
			t.lotOfLambdas();
			throw new java.io.FileNotFoundException();
		} catch (java.io.IOException e) {
			t.lotOfLambdas();
		}
		System.out.print("done");
		try {
			try {
				t.lotOfLambdas();
				throw new IllegalArgumentException();
			} catch (IllegalArgumentException e) {
				t.lotOfLambdas();
				throw e;
			}
		} catch (Exception e) {
			t.lotOfLambdas();
		}
		System.out.print("done");
		try {
			t.lotOfLambdas();
			throw new RuntimeException();
		} catch (RuntimeException e) { t.lotOfLambdas(); }
		System.out.print("done");
		testReturnMethod(t);
		testLambda(t);
		testReviewScenarios();
	}

	private static void testReturnMethod(StepOutCodeBlockPgm t) {
		if (t != null) {
			t.lotOfLambdas();
			return;
		}
		System.out.print("done");
	}

	private static void testLambda(StepOutCodeBlockPgm t) {
		Runnable r = () -> {
			if (t != null) {
				t.lotOfLambdas();
			}
			System.out.print("done");
		};
		r.run();
	}

	void lotOfLambdas() {}

	private static void testReviewScenarios() {
		differentBreakTargets(false);
		stepOutOfTryWithFinally();
		emptyCatch();
		errorNotCaughtByException();
		localClassInSiblingBlock(true);
		customRuntimeException();
		stepOutOfCatchWithFinally();
		switchCaseReturn(1);
		switchColonBlockSuccessor(1);
		switchLabeledBreak();
		labeledBlockAlreadyExecuted(true);
		forHeaderUpdater();
		loopBodyEndingInContinue();
		trailingIfInWhile();
		infiniteLoopTrailingIf();
		localClassInCatch();
	}

	static void log(String message) {
		System.out.println(message);
	}

	static void differentBreakTargets(boolean flag) {
		outer: for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				log("a");
				if (flag) {
					break outer;
				} else {
					break;
				}
			}
			log("after inner");
		}
		log("after outer");
	}

	static void stepOutOfTryWithFinally() {
		try {
			log("try");
		} finally {
			log("cleanup");
		}
		log("after");
	}

	static void emptyCatch() {
		try {
			log("try");
			throw new IllegalArgumentException();
		} catch (IllegalArgumentException e) {
		} catch (Exception e) {
			log("other");
		}
		log("after");
	}

	static void errorNotCaughtByException() {
		try {
			log("try");
			throw new AssertionError();
		} catch (Exception e) {
			log("exception");
		} catch (AssertionError e) {
			log("assertion");
		}
	}

	static void localClassInSiblingBlock(boolean flag) {
		if (flag) {
			log("if");
		}
		{
			class Local {
				void run() {
					log("local");
				}
			}
			log("sibling");
		}
	}

	static class CustomException extends RuntimeException {
		private static final long serialVersionUID = 1L;
	}

	static void customRuntimeException() {
		try {
			log("try");
			throw new CustomException();
		} catch (RuntimeException e) {
			log("runtime");
		}
	}

	static void stepOutOfCatchWithFinally() {
		try {
			throw new IllegalStateException();
		} catch (IllegalStateException e) {
			log("catch");
		} finally {
			log("cleanup");
		}
	}

	static void switchCaseReturn(int k) {
		switch (k) {
		case 1:
			log("case");
			return;
		}
		log("after switch");
	}

	static void switchColonBlockSuccessor(int k) {
		switch (k) {
		case 1: {
			log("block");
		}
			log("successor");
			break;
		}
	}

	static void switchLabeledBreak() {
		outer: for (int i = 0; i < 2; i++) {
			switch (i) {
			case 0:
				log("case");
				break outer;
			}
			log("after switch");
		}
		log("after outer");
	}

	static void labeledBlockAlreadyExecuted(boolean flag) {
		if (flag) {
			label: {
				log("labeled");
				break label;
			}
			log("current");
		}
		log("after if");
	}

	static void forHeaderUpdater() {
		for (int i = 0;
				i < 2;
				i++) {
			if (i == 0) {
				log("continue");
				continue;
			}
			log("rest");
		}
	}

	static void loopBodyEndingInContinue() {
		for (int i = 0; i < 2; i++) {
			log("body");
			continue;
		}
		log("after loop");
	}

	static void trailingIfInWhile() {
		int n = 0;
		while (n < 2) {
			n++;
			if (n == 1) {
				log("trailing");
			}
		}
		log("after while");
	}

	static void infiniteLoopTrailingIf() {
		int n = 0;
		while (true) {
			n++;
			if (n >= 3) {
				return;
			}
			if (n == 1) {
				log("inner");
			}
		}
	}

	static void localClassInCatch() {
		try {
			log("try");
			throw new IllegalStateException();
		} catch (IllegalStateException e) {
			class Local {
				void run() {
					log("local");
				}
			}
			log("handler");
		}
	}
}