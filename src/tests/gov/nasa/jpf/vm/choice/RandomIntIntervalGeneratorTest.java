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

package gov.nasa.jpf.vm.choice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class RandomIntIntervalGeneratorTest {

  @Test
  public void testMaxIsIncluded() {
    RandomIntIntervalGenerator cg = new RandomIntIntervalGenerator("test", 0, 2, 1000, 42);
    boolean sawMax = false;

    while (cg.hasMoreChoices()) {
      cg.advance();
      int value = cg.getNextChoice();
      assertTrue(value >= 0 && value <= 2);
      if (value == 2) {
        sawMax = true;
      }
    }

    assertTrue(sawMax);
  }

  @Test
  public void testGetChoiceMatchesAdvance() {
    RandomIntIntervalGenerator cg = new RandomIntIntervalGenerator("test", 0, 100, 5, 42);
    int i = 0;

    while (cg.hasMoreChoices()) {
      cg.advance();
      int value = cg.getNextChoice();
      assertEquals(value, (int) cg.getChoice(i));
      i++;
    }
  }

  @Test
  public void testLargeRange() {
    RandomIntIntervalGenerator cg = new RandomIntIntervalGenerator("test", 0, Integer.MAX_VALUE, 1, 42);
    cg.advance();
    int value = cg.getNextChoice();
    assertTrue(value >= 0);
  }

  @Test
  public void testSingleValueRange() {
    RandomIntIntervalGenerator cg = new RandomIntIntervalGenerator("test", 5, 5, 1, 42);
    cg.advance();
    int value = cg.getNextChoice();
    assertEquals(5, value);
  }
}
