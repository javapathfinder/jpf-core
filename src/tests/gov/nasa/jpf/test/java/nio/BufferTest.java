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

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.InvalidMarkException;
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

  /**
   * Since Java 9, ByteBuffer overrides position, limit, mark, reset, clear,
   * flip and rewind with ByteBuffer as return type. Code compiled for Java 9+
   * calls these signatures, e.g. clear()Ljava/nio/ByteBuffer; (see #678).
   */
  @Test
  public void testByteBufferCovariantOverrides() {
    if (verifyNoPropertyViolation()) {
      ByteBuffer buffer = ByteBuffer.allocate(8);
      assertSame(buffer, buffer.position(4));
      assertSame(buffer, buffer.mark());
      assertSame(buffer, buffer.position(6));
      assertSame(buffer, buffer.reset());
      assertEquals(4, buffer.position());
      assertSame(buffer, buffer.limit(5));
      assertSame(buffer, buffer.flip());
      assertEquals(4, buffer.limit());
      assertEquals(0, buffer.position());
      buffer.position(3);
      assertSame(buffer, buffer.rewind());
      assertEquals(0, buffer.position());
      assertSame(buffer, buffer.clear());
      assertEquals(8, buffer.limit());
    }
  }

  /** Same as {@link #testByteBufferCovariantOverrides()} for CharBuffer. */
  @Test
  public void testCharBufferCovariantOverrides() {
    if (verifyNoPropertyViolation()) {
      CharBuffer buffer = CharBuffer.allocate(8);
      assertSame(buffer, buffer.position(4));
      assertSame(buffer, buffer.mark());
      assertSame(buffer, buffer.position(6));
      assertSame(buffer, buffer.reset());
      assertEquals(4, buffer.position());
      assertSame(buffer, buffer.limit(5));
      assertSame(buffer, buffer.flip());
      assertEquals(4, buffer.limit());
      assertEquals(0, buffer.position());
      buffer.position(3);
      assertSame(buffer, buffer.rewind());
      assertEquals(0, buffer.position());
      assertSame(buffer, buffer.clear());
      assertEquals(8, buffer.limit());
    }
  }

  /** Tests mark()/reset() and the operations that discard the mark, as in the JDK. */
  @Test
  public void testMarkIsDiscardedLikeTheJdk() {
    if (verifyNoPropertyViolation()) {
      for (Buffer buffer : new Buffer[]{ByteBuffer.allocate(8), CharBuffer.allocate(8)}) {
        assertResetFails(buffer);

        buffer.position(4).mark();
        buffer.position(6);
        buffer.reset();
        assertEquals(4, buffer.position());

        buffer.position(2);            // position below the mark discards it
        assertResetFails(buffer);

        buffer.position(4).mark();
        buffer.limit(3);               // limit below the mark discards it
        assertResetFails(buffer);

        buffer.limit(8).position(1).mark();
        buffer.flip();
        assertResetFails(buffer);

        buffer.limit(8).position(1).mark();
        buffer.rewind();
        assertResetFails(buffer);

        buffer.position(1).mark();
        buffer.clear();
        assertResetFails(buffer);
      }
    }
  }

  private static void assertResetFails(Buffer buffer) {
    try {
      buffer.reset();
      fail("reset() without a mark should throw InvalidMarkException");
    } catch (InvalidMarkException expected) {
      // expected
    }
  }

  /** CharBuffer.toString() returns the chars between position and limit. */
  @Test
  public void testCharBufferToStringReturnsRemainingChars() {
    if (verifyNoPropertyViolation()) {
      CharBuffer buffer = CharBuffer.wrap("hello");
      buffer.position(1);
      buffer.limit(4);
      assertEquals("ell", buffer.toString());
      assertEquals(1, buffer.position());
    }
  }

  /**
   * Opening a file URL decodes %-escapes with ByteBuffer and CharBuffer
   * (sun.net.www.ParseUtil.decode), e.g. %20 for a space in the checkout path
   * (see #678). Writing one letter of this class's file name as %42 ('B')
   * forces that code path wherever jpf-core is checked out.
   */
  @Test
  public void testFileUrlWithPercentEscape() throws IOException {
    if (verifyNoPropertyViolation()) {
      URL url = BufferTest.class.getResource("BufferTest.class");
      assertNotNull(url);
      String escaped = url.toString().replace("/BufferTest.class", "/%42ufferTest.class");
      assertTrue(escaped.contains("%42"));

      InputStream in = new URL(escaped).openStream();
      try {
        assertEquals(0xCA, in.read());
        assertEquals(0xFE, in.read());
        assertEquals(0xBA, in.read());
        assertEquals(0xBE, in.read());
      } finally {
        in.close();
      }
    }
  }

}
