/*
 * Copyright (C) 2026, United States Government, as represented by the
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
package gov.nasa.jpf.util;

import gov.nasa.jpf.util.test.TestJPF;
import org.junit.Test;

public class FileUtilsTest extends TestJPF {

  @Test
  public void testCanonicalUnixPathWithTrailingRepeatedPathSeparators() {
    String[] paths = {"a::", "a;;", "a,,", "::", ";;"};
    String[] expected = {"a:", "a:", "a:", ":", ":"};

    for (int i = 0; i < paths.length; i++) {
      assertEquals(paths[i], expected[i], FileUtils.asCanonicalUnixPath(paths[i]));
    }
  }

  @Test
  public void testCanonicalWindowsPathWithTrailingRepeatedPathSeparators() {
    String[] paths = {"a::", "a;;", "a,,", "::", ";;"};
    String[] expected = {"a;", "a;", "a;", ";", ";"};

    for (int i = 0; i < paths.length; i++) {
      assertEquals(paths[i], expected[i], FileUtils.asCanonicalWindowsPath(paths[i]));
    }
  }
}
