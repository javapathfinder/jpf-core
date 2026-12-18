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
package gov.nasa.jpf.listener;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class InsnCounterTest {

  @Test
  public void testSortedCountsKeepsAllOpcodes() {
    InsnCounter counter = new InsnCounter();
    counter.counts[1] = 5;
    counter.counts[2] = 3;
    counter.counts[3] = 7;
    counter.counts[4] = 4;

    int[] sorted = counter.getSortedCounts();

    assertEquals(3, sorted[0]);
    assertEquals(1, sorted[1]);
    assertEquals(4, sorted[2]);
    assertEquals(2, sorted[3]);
  }
}
