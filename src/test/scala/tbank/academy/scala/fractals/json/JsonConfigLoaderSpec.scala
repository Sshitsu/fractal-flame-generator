package tbank.academy.scala.fractals.json

import cats.data.NonEmptyChain
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import tbank.academy.scala.fractals.config.ConfigLayer
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.game.color.Neon
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.presets.Energy
import tbank.academy.scala.fractals.variation.{Swirl, WeightedVariation}

class JsonConfigLoaderSpec extends AnyFlatSpec with Matchers {

  private val fullJson =
    """{
      |  "size": { "width": 800, "height": 600 },
      |  "iterations": 1000,
      |  "output": "out.png",
      |  "parallelism": 4,
      |  "seed": 7,
      |  "functions": [ { "name": "swirl", "weight": 1.0 } ],
      |  "affineParams": [ { "a": 0.5, "b": 0, "c": 0, "d": 0, "e": 0.5, "f": 0 } ],
      |  "preset": "energy",
      |  "palette": "neon"
      |}""".stripMargin

  "parse" should "read every field of a full config" in {
    JsonConfigLoader.parse(fullJson) shouldBe Right(
      ConfigLayer.empty.copy(
        width = Some(800),
        height = Some(600),
        iterations = Some(1000),
        seed = Some(7L),
        functions = Some(List(WeightedVariation(Swirl, 1.0))),
        affineParams = Some(List(AffineParams(0.5, 0, 0, 0, 0.5, 0))),
        palette = Some(Neon),
        parallelism = Some(4),
        preset = Some(Energy),
        output = Some("out.png"),
      )
    )
  }

  it should "leave missing fields empty" in {
    JsonConfigLoader.parse("{}") shouldBe Right(ConfigLayer.empty)
  }

  it should "return InvalidJson for broken JSON" in {
    JsonConfigLoader.parse("""{ "size": """).left.map(_.toChain.toList) should matchPattern {
      case Left(List(AppError.InvalidJson(_))) =>
    }
  }

  it should "return InvalidJson for unknown fields" in {
    JsonConfigLoader.parse("""{ "colour": "red" }""").left.map(_.toChain.toList) should matchPattern {
      case Left(List(AppError.InvalidJson(_))) =>
    }
  }

  it should "return InvalidJson for unknown fields inside nested objects" in {
    JsonConfigLoader.parse("""{ "size": { "width": 800, "depth": 3 } }""").left.map(_.toChain.toList) should
      matchPattern {
        case Left(List(AppError.InvalidJson(_))) =>
      }
  }

  it should "return InvalidJson for a value of a wrong type" in {
    JsonConfigLoader.parse("""{ "iterations": "many" }""").left.map(_.toChain.toList) should matchPattern {
      case Left(List(AppError.InvalidJson(_))) =>
    }
  }

  it should "report every unknown name at once" in {
    val json = """{ "functions": [ { "name": "spiral", "weight": 1.0 } ], "palette": "rainbow" }"""

    JsonConfigLoader.parse(json) shouldBe Left(
      NonEmptyChain(AppError.UnknownFunctionName("spiral"), AppError.UnknownPalette("rainbow"))
    )
  }

}
