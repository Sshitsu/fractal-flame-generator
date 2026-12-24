package tbank.academy.scala.fractals.models

import org.scalatest.Assertion
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers

class AffineParamsSpec extends AnyFlatSpec with Matchers {

  private val tolerance = 1e-9

  private def shouldBeClose(actual: Point, expected: Point): Assertion = {
    actual.x shouldBe (expected.x +- tolerance)
    actual.y shouldBe (expected.y +- tolerance)
  }

  "AffineParams" should "not move a point with identity params" in
    shouldBeClose(AffineParams(1, 0, 0, 0, 1, 0).transform(Point(0.3, -0.7)), Point(0.3, -0.7))

  it should "compute known values" in
    shouldBeClose(AffineParams(0.5, 0, 0.1, 0, 0.5, -0.2).transform(Point(1, 2)), Point(0.6, 0.8))

  it should "only shift a point when the linear part is identity" in
    shouldBeClose(AffineParams(1, 0, 2, 0, 1, -1).transform(Point(1, 1)), Point(3, 0))

  it should "take x from y via b and y from x via d" in {
    shouldBeClose(AffineParams(0, 1, 0, 0, 0, 0).transform(Point(2, 3)), Point(3, 0))
    shouldBeClose(AffineParams(0, 0, 0, 1, 0, 0).transform(Point(2, 3)), Point(0, 2))
  }

}
