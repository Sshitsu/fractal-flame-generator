package tbank.academy.scala.fractals.variation

import org.scalatest.Assertion
import org.scalatest.Inspectors.forAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.models.Point

class VariationsSpec extends AnyFlatSpec with Matchers {

  private val tolerance = 1e-9

  private val allVariations: List[Variation] = List(Linear, Sinusoidal, Spherical, Swirl)

  private val sin1 = 0.8414709848078965
  private val cos1 = 0.5403023058681398

  private def shouldBeClose(actual: Point, expected: Point): Assertion = {
    actual.x shouldBe (expected.x +- tolerance)
    actual.y shouldBe (expected.y +- tolerance)
  }

  "Linear" should "return the same point" in
    forAll(List(Point(1, 1), Point(-2.5, 3), Point(0, 0)))(point => Variation.transform(Linear, point) shouldBe point)

  "Sinusoidal" should "apply sin to each coordinate" in
    shouldBeClose(Variation.transform(Sinusoidal, Point(1, 1)), Point(sin1, sin1))

  it should "map (pi/2, -pi/2) to (1, -1)" in
    shouldBeClose(Variation.transform(Sinusoidal, Point(math.Pi / 2, -math.Pi / 2)), Point(1, -1))

  it should "return (0,0) for point (0, 0)" in
    shouldBeClose(Variation.transform(Sinusoidal, Point(0, 0)), Point(0, 0))

  "Spherical" should "keep points on the unit circle in place" in {
    shouldBeClose(Variation.transform(Spherical, Point(1, 0)), Point(1, 0))
    shouldBeClose(Variation.transform(Spherical, Point(0, -1)), Point(0, -1))
  }

  it should "invert the distance from the origin" in {
    shouldBeClose(Variation.transform(Spherical, Point(2, 0)), Point(0.5, 0))
    shouldBeClose(Variation.transform(Spherical, Point(1, 1)), Point(0.5, 0.5))
  }

  it should "return NaN at the origin without throwing" in {
    val result = Variation.transform(Spherical, Point(0, 0))
    result.x.isNaN shouldBe true
    result.y.isNaN shouldBe true
  }

  "Swirl" should "return known values on the unit circle" in {
    shouldBeClose(Variation.transform(Swirl, Point(1, 0)), Point(sin1, cos1))
    shouldBeClose(Variation.transform(Swirl, Point(0, 1)), Point(-cos1, sin1))
  }

  it should "return (0, 0) for (0, 0)" in
    shouldBeClose(Variation.transform(Swirl, Point(0, 0)), Point(0, 0))

  "Every variation" should "not throw on special points" in {
    val specialPoints = List(
      Point(0, 0),
      Point(1e-300, 1e-300),
      Point(1e300, -1e300),
      Point(Double.NaN, 0),
    )
    forAll(allVariations) { variation =>
      forAll(specialPoints)(point => noException should be thrownBy Variation.transform(variation, point))
    }
  }

  "parse" should "work for all valid functions names" in {
    val allValidVariations = List("swirl", "linear", "spherical", "sinusoidal")
    forAll(allValidVariations)(variation => Variation.parse(variation).isRight shouldBe true)
  }

  it should "return correct variation for all variations" in
    forAll(allVariations)(variation => Variation.parse(variation.name) shouldBe Right(variation))

  it should "work for all valid functions names, for any case (lower, upper)" in {
    val allValidVariations = List("SWIRL", "Linear", "spherical", "sinusoidal")
    forAll(allValidVariations)(variation => Variation.parse(variation).isRight shouldBe true)
  }

  it should "return UnknownFunctionName for unknown function name" in {
    val invalidName = "heart"
    Variation.parse(invalidName) shouldBe Left(AppError.UnknownFunctionName("heart"))
  }

}
