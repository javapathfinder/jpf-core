package java8;

import gov.nasa.jpf.util.test.TestJPF;
import org.junit.Test;

public class ScalaLambdaBootstrapTest extends TestJPF {

  @Test
  public void testScalaLambdaDeserializationBootstrap() {
    if (verifyNoPropertyViolation()) {
      try {
        Class<?> fixture = Class.forName("ScalaLambdaFixture$");
        Object module = fixture.getField("MODULE$").get(null);

        fixture.getMethod("main", String[].class)
            .invoke(module, (Object) new String[0]);

      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    }
  }
}