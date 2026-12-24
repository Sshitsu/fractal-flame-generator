package tbank.academy.scala.fractals.render

import cats.data.{NonEmptyChain, NonEmptyList}
import cats.data.Validated.{Invalid, Valid}
import fs2.io.file.Path
import org.scalatest.Inspectors.forAll
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import tbank.academy.scala.fractals.config.{RenderConfig, RenderConfigRaw, Size}
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.game.color.Warm
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.variation.{Swirl, WeightedVariation}

class RenderConfigSpec extends AnyFlatSpec with Matchers {

  private val validAffine = AffineParams(0.5, 0.5, 0.5, 0.5, 0.5, 0.5)

  val validRawConfig =
    RenderConfigRaw(
      1234,
      Size(1920, 1080),
      25000,
      List(AffineParams(0.5, 0.5, 0.5, 0.5, 0.5, 0.5)),
      List(WeightedVariation(Swirl, 1.0)),
      "test.png",
      Warm,
      1
    )

  val expected = RenderConfig(
    1234L,
    Size(1920, 1080),
    25000,
    NonEmptyList.one(AffineParams(0.5, 0.5, 0.5, 0.5, 0.5, 0.5)),
    NonEmptyList.one(WeightedVariation(Swirl, 1.0)),
    Path("test.png"),
    Warm,
    1
  )

  "validate" should "create RenderConfig for valid values" in {
    val result = RenderConfig.validate(validRawConfig)

    result shouldBe Valid(expected)
  }

  it should "return one AppError when one argument is invalid" in {
    val result = RenderConfig.validate(validRawConfig.copy(iterations = 0))

    result shouldBe Invalid(NonEmptyChain(AppError.NonPositiveValue("iterations", 0)))
  }

  it should "return list of AppErrors when more than arguments are invalid" in {
    val result = RenderConfig.validate(validRawConfig.copy(iterations = 0, size = Size(0, 1024)))

    result shouldBe
      Invalid(NonEmptyChain(AppError.NonPositiveValue("width", 0), AppError.NonPositiveValue("iterations", 0)))

  }

  it should "return NonPositiveValue when size is less than 0" in {
    RenderConfig.validate(validRawConfig.copy(size = Size(-5, 1080))) shouldBe
      Invalid(NonEmptyChain(AppError.NonPositiveValue("width", -5)))
  }

  it should "return NonPositiveValue when both (width, height) are non-positive" in {
    RenderConfig.validate(validRawConfig.copy(size = Size(-5, -100))) shouldBe
      Invalid(NonEmptyChain(AppError.NonPositiveValue("width", -5), AppError.NonPositiveValue("height", -100)))
  }

  it should "return ImageTooLarge when the image is too large" in {
    RenderConfig.validate(validRawConfig.copy(size = Size(20000, 20000))) shouldBe
      Invalid(NonEmptyChain(AppError.ImageTooLarge(20000, 20000, RenderConfig.MaxPixels)))
  }

  it should "return ImageTooLarge when width * height overflows Int" in {
    RenderConfig.validate(validRawConfig.copy(size = Size(50000, 50000))) shouldBe
      Invalid(NonEmptyChain(AppError.ImageTooLarge(50000, 50000, RenderConfig.MaxPixels)))
  }

  it should "return EmptyListOfAffineParams when affineParams is empty" in {
    RenderConfig.validate(validRawConfig.copy(affineParams = Nil)) shouldBe
      Invalid(NonEmptyChain(AppError.EmptyListOfAffineParams()))
  }

  it should "return NonFiniteAffineParams one of affine param is infinity" in {
    val broken = validAffine.copy(c = Double.PositiveInfinity)
    RenderConfig.validate(validRawConfig.copy(affineParams = List(validAffine, broken))) shouldBe
      Invalid(NonEmptyChain(AppError.NonFiniteAffineParams(broken)))
  }

  it should "return NonFiniteAffineParams when one of affine param is NaN" in {
    val broken = validAffine.copy(c = Double.NaN)
    RenderConfig.validate(validRawConfig.copy(affineParams = List(validAffine, broken))) shouldBe
      Invalid(NonEmptyChain(AppError.NonFiniteAffineParams(broken)))
  }

  it should "return EmptyListOfFunctions when functions is empty" in {
    val result = RenderConfig.validate(validRawConfig.copy(functions = Nil))

    result shouldBe Invalid(NonEmptyChain(AppError.EmptyListOfFunctions()))
  }

  it should "return InvalidWeight when weights are Nan, infinity or negative numbers" in
    forAll(List(0.0, -1.0, Double.PositiveInfinity)) { weight =>
      RenderConfig.validate(validRawConfig.copy(functions = List(WeightedVariation(Swirl, weight)))) shouldBe
        Invalid(NonEmptyChain(AppError.InvalidWeight("swirl", weight)))
    }

  it should "return InvalidOutputExtension when extension is not .png" in {
    val result = RenderConfig.validate(validRawConfig.copy(outputPath = "test.txt"))

    result shouldBe Invalid(NonEmptyChain(AppError.InvalidOutputExtension("test.txt")))
  }

  it should "return valid config for upper case .PNG" in {
    val result = RenderConfig.validate(validRawConfig.copy(outputPath = "test.PNG"))

    result shouldBe Valid(expected.copy(outputPath = Path("test.PNG")))
  }

  it should "return InvalidOutputPath when path is invalid" in {
    val invalidPath = "res\u0000ult.png"
    val result      = RenderConfig.validate(validRawConfig.copy(outputPath = invalidPath))

    result shouldBe Invalid(NonEmptyChain(AppError.InvalidOutputPath(invalidPath)))
  }

}
