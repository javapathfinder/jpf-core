import java.io._
object ScalaLambdaFixture {
  def main(args: Array[String]): Unit = {
    val f: Int => Int = x => x + 1
    val bytes = new ByteArrayOutputStream()
    val out = new ObjectOutputStream(bytes)
    out.writeObject(f)
    out.close()
    val in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray))
    val restored = in.readObject().asInstanceOf[Int => Int]
    in.close()
    assert(restored(41) == 42)
  }
}
