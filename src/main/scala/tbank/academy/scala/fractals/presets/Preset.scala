package tbank.academy.scala.fractals.presets

import tbank.academy.scala.fractals.config.ConfigLayer
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.game.color._
import tbank.academy.scala.fractals.variation._

sealed trait Preset {

  def name: String
  def configLayer: ConfigLayer

}

object Preset {

  def parse(str: String): Either[AppError, Preset] = str match {
    case Chill.name  => Right(Chill)
    case Energy.name => Right(Energy)
    case Focus.name  => Right(Focus)
    case Party.name  => Right(Party)
    case _           => Left(AppError.UnknownPreset(str))
  }

}

case object Chill extends Preset {

  override val name: String = "chill"

  override val configLayer: ConfigLayer = ConfigLayer.empty.copy(
    width = Some(1920),
    height = Some(1080),
    iterations = Some(25000),
    functions = Some(List(WeightedVariation(Sinusoidal, 1.0), WeightedVariation(Linear, 0.5))),
    palette = Some(Cold),
  )

}

case object Energy extends Preset {

  override val name: String = "energy"

  override val configLayer: ConfigLayer = ConfigLayer.empty.copy(
    width = Some(1920),
    height = Some(1080),
    iterations = Some(3_000_000),
    functions = Some(List(WeightedVariation(Swirl, 1.0), WeightedVariation(Spherical, 0.6))),
    palette = Some(Warm),
  )

}

case object Focus extends Preset {

  override val name: String = "focus"

  override val configLayer: ConfigLayer = ConfigLayer.empty.copy(
    width = Some(1080),
    height = Some(1080),
    iterations = Some(2_000_000),
    functions = Some(List(WeightedVariation(Linear, 1.0), WeightedVariation(Spherical, 0.4))),
    palette = Some(Mono),
  )

}

case object Party extends Preset {

  override val name: String = "party"

  override val configLayer: ConfigLayer = ConfigLayer.empty.copy(
    width = Some(1920),
    height = Some(1080),
    iterations = Some(4_000_000),
    functions = Some(
      List(
        WeightedVariation(Swirl, 1.0),
        WeightedVariation(Sinusoidal, 1.0),
        WeightedVariation(Spherical, 0.5),
        WeightedVariation(Linear, 0.5),
      )
    ),
    palette = Some(Neon),
  )

}
