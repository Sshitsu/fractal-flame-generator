package tbank.academy.scala.fractals.game.image

import tbank.academy.scala.fractals.config.Size
import tbank.academy.scala.fractals.game.color.RGB
import tbank.academy.scala.fractals.game.flame.Canvas.Pixel

object ToneMapping {

  def develop(canvas: Map[Int, Pixel], size: Size): Vector[RGB] = {
    val pixelCount = size.width * size.height

    canvas.values.map(_.hits).maxOption match {
      case None          => Vector.fill(pixelCount)(RGB.Black)
      case Some(maxHits) =>
        Vector.tabulate(pixelCount)(index => canvas.get(index).fold(RGB.Black)(pixel => pixelColor(pixel, maxHits)))
    }
  }

  private def pixelColor(pixel: Pixel, maxHits: Long): RGB = {
    val brightness          = math.log1p(pixel.hits.toDouble) / math.log1p(maxHits.toDouble)
    val correctedBrightness = correctGamma(brightness)
    RGB(
      channel(pixel.redSum, pixel.hits, correctedBrightness),
      channel(pixel.greenSum, pixel.hits, correctedBrightness),
      channel(pixel.blueSum, pixel.hits, correctedBrightness),
    )
  }

  private def correctGamma(brightness: Double): Double = math.pow(brightness, 1 / 2.2)

  private def channel(sum: Long, hits: Long, brightness: Double): Int = (sum.toDouble / hits * brightness).toInt

}
