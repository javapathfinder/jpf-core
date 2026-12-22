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
package gov.nasa.jpf.test.java.nio;

import gov.nasa.jpf.util.test.TestJPF;
import org.junit.Test;

import java.nio.Buffer;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Scanner;

public class BufferTest extends TestJPF {

  /**
   * This test case checks to see if the missing
   * class java.nio.Buffer.<init>(IIII)V issue
   * is resolved and fails otherwise
   */
  @Test
  public void testByteBufferConstructor() {
    if (verifyNoPropertyViolation()) {
      byte[] bytes1 = "Buffer".getBytes(StandardCharsets.UTF_8);
      byte[] bytes2 = "testBuffer".getBytes(StandardCharsets.UTF_8);

      ByteBuffer buffer1 = ByteBuffer.wrap(bytes1);
      ByteBuffer buffer2 = ByteBuffer.wrap(bytes2);
      buffer2.position(4);

      assertTrue(buffer1.equals(buffer2));
    }
  }

  @Test
  public void testCharBufferConstructor() {
    if(verifyNoPropertyViolation()) {
      Random random = new Random();
      byte[] bytes = new byte[8];
      random.nextBytes(bytes);
      new Scanner(new String(bytes));
    }
  }

  /** Tests that putting a string writes all of its characters. */
  @Test
  public void testCharBufferPutString() {
    if (verifyNoPropertyViolation()) {
      CharBuffer buffer = CharBuffer.allocate(8);
      buffer.put('>');
      assertSame(buffer, buffer.put("hello"));
      assertEquals(6, buffer.position());
      assertEquals(">hello\0\0", new String(buffer.array()));

      buffer.put("");
      assertEquals(6, buffer.position());
    }
  }

  /** Tests that putting part of a string writes exactly the given range. */
  @Test
  public void testCharBufferPutStringRange() {
    if (verifyNoPropertyViolation()) {
      CharBuffer buffer = CharBuffer.allocate(4);
      assertSame(buffer, buffer.put("hello", 1, 4));
      assertEquals(3, buffer.position());
      assertEquals("ell\0", new String(buffer.array()));
    }
  }

  /** Tests that a string that does not fit leaves the buffer unchanged. */
  @Test
  public void testCharBufferPutStringOverflow() {
    if (verifyNoPropertyViolation()) {
      CharBuffer buffer = CharBuffer.allocate(4);
      try {
        buffer.put("hello");
        fail("string exceeding the remaining space should throw BufferOverflowException");
      } catch (BufferOverflowException expected) {
        assertEquals(0, buffer.position());
        assertEquals("\0\0\0\0", new String(buffer.array()));
      }
    }
  }

  /** Tests that an invalid range throws IndexOutOfBoundsException and leaves the buffer unchanged. */
  @Test
  public void testCharBufferPutStringInvalidRange() {
    if (verifyNoPropertyViolation()) {
      CharBuffer buffer = CharBuffer.allocate(4);
      int[][] ranges = { {2, 1}, {-1, 1}, {0, 3} };
      for (int[] range : ranges) {
        try {
          buffer.put("hi", range[0], range[1]);
          fail("range " + range[0] + ".." + range[1] + " should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
          assertEquals(0, buffer.position());
          assertEquals("\0\0\0\0", new String(buffer.array()));
        }
      }
    }
  }

  /** Tests that a range past the end of the string is reported before a lack of space. */
  @Test
  public void testCharBufferPutStringRangeCheckedBeforeOverflow() {
    if (verifyNoPropertyViolation()) {
      CharBuffer buffer = CharBuffer.allocate(2);
      try {
        buffer.put("hi", 0, 5);
        fail("range past the end of the string should throw IndexOutOfBoundsException");
      } catch (IndexOutOfBoundsException expected) {
        assertEquals(0, buffer.position());
      }
    }
  }

  /** Tests that reducing the limit also reduces a position beyond it. */
  @Test
  public void testLowerLimitClampsPosition() {
    if (verifyNoPropertyViolation()) {
      for (Buffer buffer : new Buffer[]{ByteBuffer.allocate(8), CharBuffer.allocate(8)}) {
        buffer.position(6);
        assertSame(buffer, buffer.limit(2));
        assertEquals(2, buffer.limit());
        assertEquals(2, buffer.position());
        assertEquals(0, buffer.remaining());
        assertFalse(buffer.hasRemaining());

        buffer.limit(0);
        assertEquals(0, buffer.position());
        assertEquals(0, buffer.remaining());
        assertEquals(8, buffer.capacity());

        buffer.limit(8);
        assertEquals(0, buffer.position());
        assertEquals(8, buffer.remaining());
      }
    }
  }

  /** Tests that changing the limit keeps a position that is still valid. */
  @Test
  public void testLimitPreservesPositionWithinBounds() {
    if (verifyNoPropertyViolation()) {
      for (Buffer buffer : new Buffer[]{ByteBuffer.allocate(8), CharBuffer.allocate(8)}) {
        buffer.position(2);
        buffer.limit(6);
        assertEquals(2, buffer.position());
        assertEquals(4, buffer.remaining());
        assertTrue(buffer.hasRemaining());

        buffer.limit(2);
        assertEquals(2, buffer.position());
        assertEquals(0, buffer.remaining());

        buffer.limit(8);
        assertEquals(2, buffer.position());
        assertEquals(6, buffer.remaining());
      }
    }
  }

  /** Tests that an invalid limit leaves the buffer state unchanged. */
  @Test
  public void testInvalidLimitPreservesState() {
    if (verifyNoPropertyViolation()) {
      for (Buffer buffer : new Buffer[]{ByteBuffer.allocate(8), CharBuffer.allocate(8)}) {
        buffer.position(4);
        buffer.limit(6);
        for (int invalidLimit : new int[]{-1, 9}) {
          try {
            buffer.limit(invalidLimit);
            fail("invalid limit should throw IllegalArgumentException");
          } catch (IllegalArgumentException expected) {
            assertEquals(6, buffer.limit());
            assertEquals(4, buffer.position());
            assertEquals(2, buffer.remaining());
          }
        }
      }
    }
  }

  /** Tests that a buffer exhausted by lowering its limit can still be sliced. */
  @Test
  public void testSliceAfterLoweringLimitBelowPosition() {
    if (verifyNoPropertyViolation()) {
      ByteBuffer buffer = ByteBuffer.allocate(8);
      buffer.position(6);
      ((Buffer) buffer).limit(2);

      ByteBuffer slice = buffer.slice();
      assertEquals(0, slice.capacity());
      assertEquals(0, slice.position());
      assertEquals(0, slice.limit());
    }
  }

}
