package tbank.academy.scala.fractals.cli

import cats.data.NonEmptyChain
import fs2.io.file.Path
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import tbank.academy.scala.fractals.config.ConfigLayer
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.game.color.Neon
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.presets.Party
import tbank.academy.scala.fractals.variation.{Linear, Swirl, WeightedVariation}

class CliArgsSpec extends AnyFlatSpec with Matchers {

  "parse" should "return an empty layer when there are no arguments" in {
    CliParser.parse(Nil) shouldBe Right(CliResult(ConfigLayer.empty, None))
  }

  it should "parse every supported flag" in {
    val args = List(
      "-w",
      "800",
      "-h",
      "600",
      "-i",
      "1000",
      "-o",
      "out.png",
      "--seed",
      "-42",
      "-f",
      "swirl:1.0,linear:0.5",
      "-ap",
      "0.5,0,-0.5,0,0.5,-0.5",
      "--palette",
      "neon",
      "--preset",
      "party",
      "--config",
      "my.json",
      "--parallelism",
      "4",
    )

    CliParser.parse(args) shouldBe Right(
      CliResult(
        ConfigLayer.empty.copy(
          width = Some(800),
          height = Some(600),
          iterations = Some(1000),
          seed = Some(-42L),
          functions = Some(List(WeightedVariation(Swirl, 1.0), WeightedVariation(Linear, 0.5))),
          affineParams = Some(List(AffineParams(0.5, 0, -0.5, 0, 0.5, -0.5))),
          palette = Some(Neon),
          parallelism = Some(4),
          preset = Some(Party),
          output = Some("out.png"),
        ),
        Some("my.json"),
      )
    )
  }

  it should "split affine params into groups of six" in {
    val result = CliParser.parse(List("-ap", "1,0,0,0,1,0,0.5,0,0,0,0.5,0"))

    result.map(_.layer.affineParams) shouldBe Right(
      Some(List(AffineParams(1, 0, 0, 0, 1, 0), AffineParams(0.5, 0, 0, 0, 0.5, 0)))
    )
  }

  it should "return UnknownArgument for an unknown flag" in {
    CliParser.parse(List("--colour", "red")) shouldBe Left(NonEmptyChain(AppError.UnknownArgument("--colour")))
  }

  it should "return MissingValueAfterFlag for a flag without a value at the end" in {
    CliParser.parse(List("-w")) shouldBe Left(NonEmptyChain(AppError.MissingValueAfterFlag("-w")))
  }

  it should "return MissingValueAfterFlag for a flag followed by another flag" in {
    CliParser.parse(List("-w", "-h", "600")) shouldBe Left(NonEmptyChain(AppError.MissingValueAfterFlag("-w")))
  }

  it should "return InvalidNumber for a non-numeric value" in {
    CliParser.parse(List("-w", "abc")) shouldBe Left(NonEmptyChain(AppError.InvalidNumber("width", "abc")))
  }

  it should "return every invalid value at once" in {
    CliParser.parse(List("-w", "abc", "--palette", "rainbow")) shouldBe Left(
      NonEmptyChain(AppError.InvalidNumber("width", "abc"), AppError.UnknownPalette("rainbow"))
    )
  }

  it should "return InvalidFunctionFormat for a function without a weight" in {
    CliParser.parse(List("-f", "swirl")) shouldBe Left(NonEmptyChain(AppError.InvalidFunctionFormat("swirl")))
  }

  it should "return InvalidAffineParamsFormat when affine params are not multiple of six" in {
    val value = "1,2,3,4,5,6,7"

    CliParser.parse(List("-ap", value)) shouldBe Left(NonEmptyChain(AppError.InvalidAffineParamsFormat(value)))
  }

  "parseBenchmark" should "separate render settings, worker counts and report path" in {
    val args = List(
      "--width",
      "800",
      "--parallelism",
      "1,2,4,8",
      "--output",
      "reports/custom.md"
    )

    CliParser.parseBenchmark(args) shouldBe Right(
      BenchmarkArgs(
        renderArgs = CliResult(ConfigLayer.empty.copy(width = Some(800)), None),
        workerCounts = Some(List(1, 2, 4, 8)),
        reportPath = Path("reports/custom.md")
      )
    )
  }

  it should "keep the config path and use the default report path" in {
    CliParser.parseBenchmark(List("--config", "my.json")) shouldBe Right(
      BenchmarkArgs(
        renderArgs = CliResult(ConfigLayer.empty, Some("my.json")),
        workerCounts = None,
        reportPath = Path("benchmark.md")
      )
    )
  }

  it should "reject a non-positive worker count in a benchmark list" in {
    CliParser.parseBenchmark(List("--parallelism", "1,0,4")) shouldBe
      Left(NonEmptyChain.one(AppError.NonPositiveValue("parallelism", 0L)))
  }

  it should "reject a non-numeric worker count in a benchmark list" in {
    CliParser.parseBenchmark(List("--parallelism", "1,abc")) shouldBe
      Left(NonEmptyChain.one(AppError.InvalidNumber("parallelism", "abc")))
  }

  it should "reject an invalid report path before starting the benchmark" in {
    val invalidPath = "benchmark" + 0.toChar + ".md"

    CliParser.parseBenchmark(List("--output", invalidPath)) shouldBe
      Left(NonEmptyChain.one(AppError.InvalidOutputPath(invalidPath)))
  }

}
