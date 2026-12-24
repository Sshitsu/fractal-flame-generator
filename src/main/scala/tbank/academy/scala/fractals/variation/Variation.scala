package tbank.academy.scala.fractals.variation

import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.models.Point

final case class WeightedVariation(variation: Variation, weight: Double)

sealed trait Variation { def name: String }

case object Linear extends Variation {
  override val name: String = "linear"
}

case object Sinusoidal extends Variation {
  override val name: String = "sinusoidal"
}

case object Spherical extends Variation {
  override val name: String = "spherical"
}

case object Swirl extends Variation {
  override val name: String = "swirl"
}

object Variation {

  def transform(variation: Variation, point: Point): Point = variation match {
    case Linear     => point
    case Sinusoidal => Point(math.sin(point.x), math.sin(point.y))
    case Spherical  =>
      val radiusSquared = point.radiusSquared
      Point(1 / radiusSquared * point.x, 1 / radiusSquared * point.y)
    case Swirl =>
      val radiusSquared = point.radiusSquared
      val sinR2         = math.sin(radiusSquared)
      val cosR2         = math.cos(radiusSquared)
      Point(
        point.x * sinR2 - point.y * cosR2,
        point.x * cosR2 + point.y * sinR2
      )
  }

  def parse(str: String): Either[AppError, Variation] = str.trim.toLowerCase match {
    case Linear.name     => Right(Linear)
    case Sinusoidal.name => Right(Sinusoidal)
    case Spherical.name  => Right(Spherical)
    case Swirl.name      => Right(Swirl)
    case _               => Left(AppError.UnknownFunctionName(str))
  }

}
