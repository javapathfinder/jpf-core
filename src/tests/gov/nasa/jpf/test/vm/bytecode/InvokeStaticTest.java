package gov.nasa.jpf.test.vm.bytecode;

import gov.nasa.jpf.util.test.TestJPF;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import org.junit.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class InvokeStaticTest extends TestJPF {

  static class Target {
    public static int staticMethod() {
      return 42;
    }
  }

  private static final String CALLER_INTERNAL = "gov/nasa/jpf/test/vm/bytecode/InvokeStaticCaller";
  private static final String TARGET_INTERNAL = "gov/nasa/jpf/test/vm/bytecode/InvokeStaticTarget";
  private static final String CALLER_NAME = CALLER_INTERNAL.replace('/', '.');
  private static final String TARGET_NAME = TARGET_INTERNAL.replace('/', '.');

  private static byte[] generateCaller() {
    ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
    cw.visit(Opcodes.V11, Opcodes.ACC_PUBLIC, CALLER_INTERNAL, null, "java/lang/Object",
        new String[] { "java/lang/Runnable" });

    MethodVisitor init = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
    init.visitCode();
    init.visitVarInsn(Opcodes.ALOAD, 0);
    init.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    init.visitInsn(Opcodes.RETURN);
    init.visitMaxs(0, 0);
    init.visitEnd();

    MethodVisitor run = cw.visitMethod(Opcodes.ACC_PUBLIC, "run", "()V", null, null);
    run.visitCode();
    run.visitMethodInsn(Opcodes.INVOKESTATIC, TARGET_INTERNAL, "instanceMethod", "()V", false);
    run.visitInsn(Opcodes.RETURN);
    run.visitMaxs(0, 0);
    run.visitEnd();

    cw.visitEnd();
    return cw.toByteArray();
  }

  private static byte[] generateTarget() {
    ClassWriter cw = new ClassWriter(ClassWriter.COMPUTE_MAXS | ClassWriter.COMPUTE_FRAMES);
    cw.visit(Opcodes.V11, Opcodes.ACC_PUBLIC, TARGET_INTERNAL, null, "java/lang/Object", null);

    MethodVisitor clinit = cw.visitMethod(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
    clinit.visitCode();
    clinit.visitTypeInsn(Opcodes.NEW, "java/lang/AssertionError");
    clinit.visitInsn(Opcodes.DUP);
    clinit.visitLdcInsn("clinit should not run");
    clinit.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/AssertionError", "<init>",
        "(Ljava/lang/String;)V", false);
    clinit.visitInsn(Opcodes.ATHROW);
    clinit.visitMaxs(0, 0);
    clinit.visitEnd();

    MethodVisitor m = cw.visitMethod(Opcodes.ACC_PUBLIC, "instanceMethod", "()V", null, null);
    m.visitCode();
    m.visitInsn(Opcodes.RETURN);
    m.visitMaxs(0, 0);
    m.visitEnd();

    cw.visitEnd();
    return cw.toByteArray();
  }

  private static Path writeGeneratedClasses() throws IOException {
    Path dir = Files.createTempDirectory("jpf-invokestatic-test");
    Path callerPath = dir.resolve(CALLER_INTERNAL + ".class");
    Path targetPath = dir.resolve(TARGET_INTERNAL + ".class");
    Files.createDirectories(callerPath.getParent());
    Files.write(callerPath, generateCaller());
    Files.write(targetPath, generateTarget());
    return dir;
  }

  private static void deleteRecursively(Path dir) throws IOException {
    try (Stream<Path> walk = Files.walk(dir)) {
      walk.sorted(Comparator.reverseOrder()).forEach(path -> {
        try {
          Files.deleteIfExists(path);
        } catch (IOException ignored) {
          // best-effort temp cleanup
        }
      });
    }
  }

  public static void main(String[] args) {
    runTestsOfThisClass(args);
  }

  @Test
  public void testStaticInvokeSucceeds() {
    if (verifyNoPropertyViolation()) {
      int v = Target.staticMethod();
      if (v != 42) {
        throw new AssertionError("unexpected value: " + v);
      }
    }
  }

  @Test
  public void testStaticInvokeOnInstanceMethodThrowsICCE() throws Exception {
    Path tempDir = isJPFRun() ? null : writeGeneratedClasses();
    try {
      String[] args = (tempDir == null)
          ? new String[0]
          : new String[] { "+classpath=" + tempDir.toString().replace('\\', '/') };
      if (verifyUnhandledExceptionDetails(
          "java.lang.IncompatibleClassChangeError",
          "Expected static method " + TARGET_NAME + ".instanceMethod()V",
          args)) {
        Runnable caller = (Runnable) Class.forName(CALLER_NAME).getDeclaredConstructor().newInstance();
        caller.run();
      }
    } finally {
      if (tempDir != null) {
        deleteRecursively(tempDir);
      }
    }
  }
}
