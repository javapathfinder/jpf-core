package gov.nasa.jpf.test.java.lang;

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
  public void testStackTraceElementToString() {
    if (verifyNoPropertyViolation()) {
      assertEquals("C.run(Unknown Source)", new StackTraceElement("C", "run", null, -1).toString());
      assertEquals("C.run(Unknown Source)", new StackTraceElement("C", "run", null, 42).toString());
      assertEquals("C.run(C.java)", new StackTraceElement("C", "run", "C.java", -1).toString());
      assertEquals("C.run(C.java:42)", new StackTraceElement("C", "run", "C.java", 42).toString());
    }
  }
}
