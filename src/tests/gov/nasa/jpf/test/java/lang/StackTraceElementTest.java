package gov.nasa.jpf.test.java.lang;

import java.util.HashSet;
import java.util.Set;

import org.junit.Test;

import gov.nasa.jpf.util.test.TestJPF;

public class StackTraceElementTest extends TestJPF {

  @Test
  public void testEqualStackTraceElements() {
    if (verifyNoPropertyViolation()) {
      StackTraceElement first =
          new StackTraceElement("Example", "run", "Example.java", 42);
      StackTraceElement second =
          new StackTraceElement("Example", "run", "Example.java", 42);

      assertTrue(first.equals(second));
      assertTrue(second.equals(first));
      assertEquals(first.hashCode(), second.hashCode());
    }
  }

  @Test
  public void testDifferentStackTraceElements() {
    if (verifyNoPropertyViolation()) {
      StackTraceElement original =
          new StackTraceElement("Example", "run", "Example.java", 42);

      assertFalse(original.equals(
          new StackTraceElement("Other", "run", "Example.java", 42)));

      assertFalse(original.equals(
          new StackTraceElement("Example", "other", "Example.java", 42)));

      assertFalse(original.equals(
          new StackTraceElement("Example", "run", "Other.java", 42)));

      assertFalse(original.equals(
          new StackTraceElement("Example", "run", "Example.java", 43)));
    }
  }

  @Test
  public void testNullFileNameEquality() {
    if (verifyNoPropertyViolation()) {
      StackTraceElement first =
          new StackTraceElement("Example", "run", null, 42);
      StackTraceElement second =
          new StackTraceElement("Example", "run", null, 42);

      assertTrue(first.equals(second));
      assertEquals(first.hashCode(), second.hashCode());

      StackTraceElement third =
          new StackTraceElement("Example", "run", "Example.java", 42);

      assertFalse(first.equals(third));
    }
  }

  @Test
  public void testHashSetDeduplication() {
    if (verifyNoPropertyViolation()) {
      StackTraceElement first =
          new StackTraceElement("Example", "run", "Example.java", 42);
      StackTraceElement second =
          new StackTraceElement("Example", "run", "Example.java", 42);

      Set<StackTraceElement> elements = new HashSet<StackTraceElement>();
      elements.add(first);
      elements.add(second);

      assertEquals(1, elements.size());
    }
  }
}
