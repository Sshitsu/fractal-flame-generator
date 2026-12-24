package tbank.academy.scala.fractals.models

final case class Point(x: Double, y: Double) {

  def radiusSquared: Double = x * x + y * y
  def isFinite: Boolean     = x.isFinite && y.isFinite

}
