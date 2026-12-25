/*
 * Copyright (C) 2014, United States Government, as represented by the
 * Administrator of the National Aeronautics and Space Administration.
 * All rights reserved.
 *
 * The Java Pathfinder core (jpf-core) platform is licensed under the
 * Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package gov.nasa.jpf.test.java.lang.invoke;

import gov.nasa.jpf.util.test.TestJPF;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

import org.junit.Test;

/**
 * Checks that field accesses through a VarHandle are scheduling points, so
 * JPF can find races that happen only through VarHandle.get and VarHandle.set.
 * These tests only make sense under JPF.
 */
public class VarHandleTest extends TestJPF {

  static class Box {
    volatile int x;
  }

  static VarHandle intHandle() throws Exception {
    return MethodHandles.lookup().findVarHandle(Box.class, "x", int.class);
  }

  /**
   * Two unsynchronized read-modify-write updates: JPF must find the order in
   * which both threads read 0 and one update is lost.
   */
  @Test
  public void testLostUpdateIsDetected() throws Exception {
    if (verifyAssertionError()) {
      Box b = new Box();
      VarHandle h = intHandle();

      Thread t = new Thread(() -> {
        int v = (int) h.get(b);
        h.set(b, v + 1);
      });
      t.start();

      int v = (int) h.get(b);
      h.set(b, v + 1);

      t.join();
      assert b.x == 2 : "lost update";
    }
  }

  /**
   * The same updates inside synchronized blocks: no ordering can lose an
   * update, so JPF must not report an error.
   */
  @Test
  public void testLockedUpdateHasNoError() throws Exception {
    if (verifyNoPropertyViolation()) {
      Box b = new Box();
      VarHandle h = intHandle();

      Thread t = new Thread(() -> {
        synchronized (b) {
          int v = (int) h.get(b);
          h.set(b, v + 1);
        }
      });
      t.start();

      synchronized (b) {
        int v = (int) h.get(b);
        h.set(b, v + 1);
      }

      t.join();
      assert b.x == 2 : "lost update";
    }
  }
}
