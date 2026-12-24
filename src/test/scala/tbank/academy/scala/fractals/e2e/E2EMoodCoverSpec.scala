package tbank.academy.scala.fractals.e2e

import cats.effect.IO
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

import javax.imageio.ImageIO
import cats.effect.unsafe.implicits.global

class E2EMoodCoverSpec extends AnyFunSuite with Matchers {

  test("CLI exits with 0 and creates a PNG with the requested dimensions") {
    val width  = 80
    val height = 48

    fs2.io.file.Files[IO].tempDirectory.use { dir =>
      IO.blocking {
        val output  = dir.toNioPath.resolve("images").resolve("cover.png")
        val log     = dir.toNioPath.resolve("cli.log")
        val javaBin = java.nio.file.Paths.get(sys.props("java.home"), "bin", "java").toString

        val command = List(
          javaBin,
          "-cp",
          sys.props("java.class.path"),
          "tbank.academy.scala.fractals.MoodCover",
          "--width",
          width.toString,
          "--height",
          height.toString,
          "--iterations",
          "2000",
          "--parallelism",
          "2",
          "--seed",
          "42",
          "--output",
          output.toString
        )

        val process = new ProcessBuilder(command: _*)
          .redirectErrorStream(true)
          .redirectOutput(log.toFile)
          .start()

        process.waitFor()

        withClue(s"MoodCover output:\n${java.nio.file.Files.readString(log)}\n") {
          process.exitValue() shouldBe 0
        }

        java.nio.file.Files.isRegularFile(output) shouldBe true

        val pngSignature = java.nio.file.Files.readAllBytes(output).take(8).map(_ & 0xff).toList
        pngSignature shouldBe List(137, 80, 78, 71, 13, 10, 26, 10)

        val image = Option(ImageIO.read(output.toFile))
          .getOrElse(fail(s"Cannot decode image: $output"))

        image.getWidth shouldBe width
        image.getHeight shouldBe height
      }
    }.unsafeRunSync()
  }

}
