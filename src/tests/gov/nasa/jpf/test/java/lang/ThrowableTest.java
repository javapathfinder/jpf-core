package gov.nasa.jpf.test.java.lang;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.fail;

import org.junit.Test;

import gov.nasa.jpf.util.test.TestJPF;

public class ThrowableTest extends TestJPF {
  @Test
  public void testSetCause() {
    if(verifyNoPropertyViolation()) {
      RuntimeException e = new RuntimeException();
      e.initCause(new NullPointerException());
    }
  }

  @Test
  public void testSuppressedExceptions() {
    if (verifyNoPropertyViolation()) {
      Throwable primary = new Throwable("primary");
      Throwable first = new Throwable("first");
      Throwable second = new Throwable("second");

      assertEquals(0, primary.getSuppressed().length);
      primary.addSuppressed(first);
      assertEquals(1, primary.getSuppressed().length);
      primary.addSuppressed(second);

      Throwable[] suppressed = primary.getSuppressed();
      assertEquals(2, suppressed.length);
      assertSame(first, suppressed[0]);
      assertSame(second, suppressed[1]);

      suppressed[0] = second;
      assertSame(first, primary.getSuppressed()[0]);

      try {
        primary.addSuppressed(null);
        fail("addSuppressed(null) should throw NullPointerException");
      } catch (NullPointerException expected) {
        // Expected.
      }

      try {
        primary.addSuppressed(primary);
        fail("self-suppression should throw IllegalArgumentException");
      } catch (IllegalArgumentException expected) {
        // Expected.
      }
    }
  }
}
