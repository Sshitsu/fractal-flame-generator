package tbank.academy.scala.fractals.game.flame

import tbank.academy.scala.fractals.game.color.RGB

object Canvas {

  def combineAllCanvases(
    first: Map[Int, Pixel],
    second: Map[Int, Pixel]
  ): Map[Int, Pixel] = second.foldLeft(first) { case (canvas, (index, pixel)) =>
    canvas.updatedWith(index) {
      case Some(existing) => Some(existing.combine(pixel))
      case None           => Some(pixel)
    }
  }

  final case class Pixel(hits: Long, redSum: Long, greenSum: Long, blueSum: Long) {

    def combine(other: Pixel): Pixel =
      Pixel(hits + other.hits, redSum + other.redSum, greenSum + other.greenSum, blueSum + other.blueSum)

  }

  object Pixel {
    def fromColor(color: RGB): Pixel = Pixel(1, color.red.toLong, color.green.toLong, color.blue.toLong)

  }

  def updateHit(canvas: Map[Int, Pixel], index: Int, color: RGB): Map[Int, Pixel] = canvas.updatedWith(index) {
    case Some(pixel) => Some(pixel.combine(Pixel.fromColor(color)))
    case None        => Some(Pixel.fromColor(color))
  }

}
