package tbank.academy.scala.fractals.game.image

import cats.effect.IO
import cats.implicits.toFoldableOps
import fs2.io.file.{Files, Path}
import fs2.{Chunk, Stream}
import tbank.academy.scala.fractals.config.Size
import tbank.academy.scala.fractals.game.color.RGB

import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

object PngWriter {

  def write(pixels: Vector[RGB], size: Size, output: Path): IO[Unit] =
    for {
      _     <- output.parent.traverse_(Files[IO].createDirectories)
      bytes <- IO.blocking(encode(pixels, size))
      _     <- Stream.chunk(Chunk.array(bytes)).through(Files[IO].writeAll(output)).compile.drain
    } yield ()

  private def encode(pixels: Vector[RGB], size: Size): Array[Byte] = {
    val image  = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_RGB)
    val output = new ByteArrayOutputStream()
    image.setRGB(0, 0, size.width, size.height, pixels.map(toPackedRgb).toArray, 0, size.width)
    ImageIO.write(image, "png", output)
    output.toByteArray
  }

  private def toPackedRgb(color: RGB): Int = (color.red << 16) | (color.green << 8) | color.blue

}
