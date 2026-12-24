package tbank.academy.scala.fractals.game.flame

import tbank.academy.scala.fractals.config.Size
import tbank.academy.scala.fractals.models.Point

object Viewport {

  def toPixel(point: Point, size: Size): Option[Int] = {
    val aspect = 1.0 * size.width / size.height

    val nx = (point.x + aspect) / (2 * aspect)
    val ny = (point.y + 1) / 2

    val px = nx * size.width
    val py = (1 - ny) * size.height

    val insideX = (px >= 0 && px < size.width)
    val insideY = (py >= 0 && py < size.height)
    if (!insideX || !insideY) None
    else Some(py.toInt * size.width + px.toInt)
  }

}
