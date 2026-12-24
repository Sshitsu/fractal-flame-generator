package tbank.academy.scala.fractals.game.flame

import cats.data.NonEmptyList
import fs2.io.file.Path
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import tbank.academy.scala.fractals.config.{RenderConfig, Size}
import tbank.academy.scala.fractals.game.color.{RGB, Warm}
import tbank.academy.scala.fractals.game.flame.Canvas.Pixel
import tbank.academy.scala.fractals.models.{AffineParams, Point}
import tbank.academy.scala.fractals.variation.{Linear, Spherical, Swirl, WeightedVariation}

class ChaosGameSpec extends AnyFlatSpec with Matchers {

  private val colors = NonEmptyList.of(RGB.Red, RGB.Orange)

  private val config = RenderConfig(
    1L,
    Size(4, 2),
    1,
    NonEmptyList.one(AffineParams(1, 0, 0, 0, 1, 0)),
    NonEmptyList.one(WeightedVariation(Linear, 1.0)),
    Path("test.png"),
    Warm,
    parallelism = 1
  )

  private val weightedFunctions = NonEmptyList.of(
    WeightedVariation(Swirl, 3.0),
    WeightedVariation(Linear, 1.0),
    WeightedVariation(Spherical, 2.0),

  )

  "chooseVariation" should "pick a function by its weight" in {
    ChaosGame.chooseVariation(weightedFunctions, 0.2) shouldBe ((Swirl, 0))
    ChaosGame.chooseVariation(weightedFunctions, 0.55) shouldBe ((Linear, 1))
    ChaosGame.chooseVariation(weightedFunctions, 0.9) shouldBe ((Spherical, 2))
  }

  it should "pick the first function for 0.0 and the last one near 1.0" in {
    ChaosGame.chooseVariation(weightedFunctions, 0.0) shouldBe ((Swirl, 0))
    ChaosGame.chooseVariation(weightedFunctions, 0.9999999) shouldBe ((Spherical, 2))
  }

  "chooseAffine" should "pick affine params uniformly by index" in {
    val first  = AffineParams(1, 0, 0, 0, 1, 0)
    val second = AffineParams(0.5, 0, 0, 0, 0.5, 0)
    val third  = AffineParams(0.5, 0, 1, 0, 0.5, 1)
    val affine = NonEmptyList.of(first, second, third)

    ChaosGame.chooseAffine(affine, 0.0) shouldBe first
    ChaosGame.chooseAffine(affine, 0.5) shouldBe second
    ChaosGame.chooseAffine(affine, 0.99) shouldBe third
  }

  "iterate" should "restart a broken point and reset warm-up" in {
    val state = State(Point(Double.NaN, 0), 0, Map.empty)

    ChaosGame.iterate(config, colors, state, 0.25, 0.75) shouldBe
      State(Point(-0.5, 0.5), ChaosGame.WarmUpSteps, Map.empty)
  }

  it should "move the point without drawing during warm-up" in {
    val state = State(Point(0.1, 0.2), 5, Map.empty)

    ChaosGame.iterate(config, colors, state, 0.0, 0.0) shouldBe
      State(Point(0.1, 0.2), 4, Map.empty)
  }

  it should "draw exactly one hit after warm-up" in {
    val state = State(Point(0, 0), 0, Map.empty)

    ChaosGame.iterate(config, colors, state, 0.0, 0.0) shouldBe
      State(Point(0, 0), 0, Map(6 -> Pixel.fromColor(RGB.Red)))
  }

  it should "keep iterating without drawing when the point leaves the frame" in {
    val state = State(Point(5, 0), 0, Map.empty)

    ChaosGame.iterate(config, colors, state, 0.0, 0.0) shouldBe
      State(Point(5, 0), 0, Map.empty)
  }

  "iterateBatch" should "apply every roll in the batch" in {
    val state = State(Point(0, 0), 0, Map.empty)
    val rolls = List((0.0, 0.0), (0.0, 0.0), (0.0, 0.0))

    ChaosGame.iterateBatch(config, colors, state, rolls).canvas shouldBe
      Map(6 -> Pixel(3, 3L * 220, 3L * 40, 3L * 30))
  }

}
