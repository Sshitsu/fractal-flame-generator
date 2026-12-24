package tbank.academy.scala.fractals.game.flame

import cats.data.NonEmptyList
import tbank.academy.scala.fractals.config.RenderConfig
import tbank.academy.scala.fractals.game.color.RGB
import tbank.academy.scala.fractals.game.flame.Canvas.{Pixel, updateHit}
import tbank.academy.scala.fractals.models.{AffineParams, Point}
import tbank.academy.scala.fractals.variation.{Variation, WeightedVariation}

object ChaosGame {

  val WarmUpSteps = 20

  def iterateBatch(
    config: RenderConfig,
    colors: NonEmptyList[RGB],
    state: State,
    rolls: List[(Double, Double)]
  ): State = rolls.foldLeft(state) { case (currentState, (affineRoll, variationRoll)) =>
    iterate(config, colors, currentState, affineRoll, variationRoll)
  }

  private[flame] def iterate(
    config: RenderConfig,
    colors: NonEmptyList[RGB],
    state: State,
    affineRoll: Double,
    variationRoll: Double
  ): State = {
    val (variation, variationIndex) = chooseVariation(config.functions, variationRoll)
    val affine                      = chooseAffine(config.affineParams, affineRoll)

    val newPoint = step(state.point, affine, variation)

    if (!newPoint.isFinite)
      State(Point(affineRoll * 2 - 1, variationRoll * 2 - 1), WarmUpSteps, canvas = state.canvas)
    else if (state.warmUpLeft > 0)
      state.copy(point = newPoint, warmUpLeft = state.warmUpLeft - 1)
    else {
      val color     = pick(colors, variationIndex % colors.size)
      val newCanvas =
        Viewport.toPixel(newPoint, config.size).fold(state.canvas)(index => updateHit(state.canvas, index, color))

      state.copy(point = newPoint, canvas = newCanvas)
    }
  }

  private[flame] def chooseVariation(
    functions: NonEmptyList[WeightedVariation],
    randomValue: Double
  ): (Variation, Int) = {
    val weights: List[Double]     = functions.map(_.weight).toList
    val upperBounds: List[Double] = weights.scanLeft(0.0)(_ + _).drop(1)
    val target                    = randomValue * weights.sum

    functions.toList
      .zip(upperBounds)
      .zipWithIndex
      .find { case ((_, bound), _) => target < bound }
      .map { case ((weighted, _), index) => (weighted.variation, index) }
      .getOrElse((functions.last.variation, functions.size - 1))
  }

  private[flame] def chooseAffine(affine: NonEmptyList[AffineParams], randomValue: Double): AffineParams = {
    val target = (randomValue * affine.size).toInt
    pick(affine, target)
  }

  private def step(point: Point, affine: AffineParams, variation: Variation): Point =
    Variation.transform(variation, affine.transform(point))

  private def pick[A](list: NonEmptyList[A], idx: Int): A = list.toList.lift(idx).getOrElse(list.head)

}

final case class State(point: Point, warmUpLeft: Int, canvas: Map[Int, Pixel])
