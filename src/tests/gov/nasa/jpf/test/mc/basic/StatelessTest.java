
/*
 * Copyright (C) 2014, United States Government, as represented by the
 * Administrator of the National Aeronautics and Space Administration.
 * All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0.
 */

package gov.nasa.jpf.test.mc.basic;

import org.junit.Test;

import gov.nasa.jpf.ListenerAdapter;
import gov.nasa.jpf.search.Search;
import gov.nasa.jpf.util.test.TestJPF;
import gov.nasa.jpf.vm.Verify;

/**
 * Regression tests for stateless (non-matching) execution mode.
 */
public class StatelessTest extends TestJPF {

  public static class RandomSearchDepthListener extends ListenerAdapter {

    static int callbackCount;
    static int minimumDepth;

    public static void reset() {
      callbackCount = 0;
      minimumDepth = Integer.MAX_VALUE;
    }

    @Override
    public void stateAdvanced(Search search) {
      callbackCount++;
      minimumDepth = Math.min(minimumDepth, search.getDepth());
    }
  }

  @Test
  public void testNumberOfPaths() {

    if (!isJPFRun()) {
      Verify.resetCounter(0);
    }

    if (verifyNoPropertyViolation("+vm.storage.class=null")) {
      int d = Verify.getInt(0, 5);
      d = 0;
      Verify.breakTransition("testNumberOfPaths");
      System.out.println("got here");
      Verify.incrementCounter(0);
    }

    if (!isJPFRun()) {
      assert Verify.getCounter(0) == 6;
    }
  }

  @Test
  public void testStatelessRandomSearch() {

    if (!isJPFRun()) {
      Verify.resetCounter(0);
    }

    if (verifyNoPropertyViolation(
        "+search.class=.search.RandomSearch",
        "+search.RandomSearch.path_limit=10",
        "+cg.randomize_choices=FIXED_SEED")) {

      Verify.incrementCounter(0);
    }

    if (!isJPFRun()) {
      if (Verify.getCounter(0) != 11) {
        fail("wrong number of paths");
      }
    }
  }

  @Test
  public void testRandomSearchDepth() {

    if (!isJPFRun()) {
      RandomSearchDepthListener.reset();
    }

    if (verifyNoPropertyViolation(
        "+search.class=.search.RandomSearch",
        "+search.RandomSearch.path_limit=10",
        "+cg.randomize_choices=FIXED_SEED",
        "+listener+=,gov.nasa.jpf.test.mc.basic.StatelessTest$RandomSearchDepthListener")) {

      Verify.getInt(0, 5);

    } else {
      assertTrue(
          "RandomSearch listener should receive stateAdvanced callbacks",
          RandomSearchDepthListener.callbackCount > 0
      );

      assertTrue(
          "RandomSearch should report positive depth",
          RandomSearchDepthListener.minimumDepth > 0
      );
    }
  }
}
