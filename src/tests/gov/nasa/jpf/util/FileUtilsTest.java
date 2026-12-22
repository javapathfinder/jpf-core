package gov.nasa.jpf.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class FileUtilsTest {

  @Test
  public void testTrailingPathSeparators () {
    for (String suffix : new String[] {"::", ";;", ",,", ":;,:"}) {
      assertEquals(":", FileUtils.asCanonicalUnixPath(suffix));
      assertEquals(";", FileUtils.asCanonicalWindowsPath(suffix));
      assertEquals("dir:", FileUtils.asCanonicalUnixPath("dir" + suffix));
      assertEquals("dir;", FileUtils.asCanonicalWindowsPath("dir" + suffix));
    }
  }

  @Test
  public void testMixedPathSeparators () {
    assertEquals("one:two:three:", FileUtils.asCanonicalUnixPath("one;,:two,,three;;"));
    assertEquals("one;two;three;", FileUtils.asCanonicalWindowsPath("one;,:two,,three;;"));
    assertEquals("C:\\one;D:\\two", FileUtils.asCanonicalWindowsPath("C:/one,;D:/two"));
  }
}
