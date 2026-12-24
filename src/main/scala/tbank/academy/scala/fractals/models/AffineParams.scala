package tbank.academy.scala.fractals.models

final case class AffineParams(a: Double, b: Double, c: Double, d: Double, e: Double, f: Double) {

  def transform(oldPoint: Point): Point = {
    val newX = a * oldPoint.x + b * oldPoint.y + c
    val newY = d * oldPoint.x + e * oldPoint.y + f
    Point(newX, newY)
  }

}
