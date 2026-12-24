package tbank.academy.scala.fractals.game.color

import cats.data.NonEmptyList
import tbank.academy.scala.fractals.errors.AppError

sealed trait Palette {

  def name: String
  def colors: NonEmptyList[RGB]

}

object Palette {

  def parse(str: String): Either[AppError, Palette] = str.trim.toLowerCase match {
    case Warm.name   => Right(Warm)
    case Cold.name   => Right(Cold)
    case Neon.name   => Right(Neon)
    case Pastel.name => Right(Pastel)
    case Mono.name   => Right(Mono)
    case _           => Left(AppError.UnknownPalette(str))
  }

}

case object Warm extends Palette {

  override val colors: NonEmptyList[RGB] = NonEmptyList.of(RGB.Red, RGB.Orange, RGB.Yellow, RGB.Pink)

  override val name: String = "warm"

}

case object Cold extends Palette {

  override val colors: NonEmptyList[RGB] = NonEmptyList.of(RGB.Blue, RGB.LightBlue, RGB.GreenBlue, RGB.Purple)

  override val name: String = "cold"

}

case object Neon extends Palette {

  override val colors: NonEmptyList[RGB] = NonEmptyList.of(RGB.NeonPink, RGB.Cyan, RGB.ToxicYellow, RGB.NeonYellow)

  override val name: String = "neon"

}

case object Pastel extends Palette {

  override val colors: NonEmptyList[RGB] = NonEmptyList.of(RGB.LightPink, RGB.LightBlue, RGB.Mint, RGB.LightOrange)

  override val name: String = "pastel"

}

case object Mono extends Palette {

  override val colors: NonEmptyList[RGB] = NonEmptyList.of(RGB.White, RGB.LightGray, RGB.Gray, RGB.DarkGray)

  override val name: String = "mono"

}
