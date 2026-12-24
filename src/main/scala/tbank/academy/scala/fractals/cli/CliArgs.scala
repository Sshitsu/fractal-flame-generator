package tbank.academy.scala.fractals.cli

import cats.data.{NonEmptyChain, ValidatedNec}
import cats.syntax.all._
import fs2.io.file.Path
import tbank.academy.scala.fractals.config.{ConfigLayer, RenderConfig}
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.game.color.Palette
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.presets.Preset
import tbank.academy.scala.fractals.variation.{Variation, WeightedVariation}

import scala.annotation.tailrec

final case class CliResult(layer: ConfigLayer, configPath: Option[String])

final case class BenchmarkArgs(
    renderArgs: CliResult,
    workerCounts: Option[List[Int]],
    reportPath: Path
)

final case class RawArgs(
    width: Option[String],
    height: Option[String],
    iterations: Option[String],
    output: Option[String],
    seed: Option[String],
    functions: Option[String],
    affineParams: Option[String],
    palette: Option[String],
    preset: Option[String],
    config: Option[String],
    parallelism: Option[String],
)

object RawArgs {
  val empty: RawArgs = RawArgs(None, None, None, None, None, None, None, None, None, None, None)
}

object CliParser {

  def parse(args: List[String]): Either[NonEmptyChain[AppError], CliResult] =
    parseRaw(args).leftMap(NonEmptyChain.one).flatMap(raw => toLayer(raw).toEither)

  def parseBenchmark(args: List[String]): Either[NonEmptyChain[AppError], BenchmarkArgs] =
    parseRaw(args).leftMap(NonEmptyChain.one).flatMap { raw =>
      val renderArgs   = toLayer(raw.copy(parallelism = None, output = None))
      val workerCounts = raw.parallelism.traverse(parseWorkerCounts)
      val reportPath   = RenderConfig.parsePath(raw.output.getOrElse("benchmark.md"))

      (renderArgs, workerCounts, reportPath)
        .mapN(BenchmarkArgs.apply)
        .toEither
    }

  private def toLayer(raw: RawArgs): ValidationResult[CliResult] =
    (
      raw.width.traverse(parseInt("width")),
      raw.height.traverse(parseInt("height")),
      raw.iterations.traverse(parseInt("iterations")),
      raw.seed.traverse(parseLong("seed")),
      raw.functions.traverse(parseFunctions),
      raw.affineParams.traverse(parseAffineParams),
      raw.palette.traverse(value => Palette.parse(value).toValidatedNec),
      raw.parallelism.traverse(parseInt("parallelism")),
      raw.preset.traverse(value => Preset.parse(value).toValidatedNec),
      raw.output.validNec[AppError],
    ).mapN(ConfigLayer.apply).map(layer => CliResult(layer, raw.config))

  private def parseWorkerCounts(value: String): ValidationResult[List[Int]] =
    value.split(",", -1).toList.traverse { token =>
      parseInt("parallelism")(token).andThen { workers =>
        if (workers > 0) workers.validNec[AppError]
        else AppError.NonPositiveValue("parallelism", workers.toLong).invalidNec[Int]
      }
    }

  private def parseInt(field: String)(value: String): ValidationResult[Int] =
    value.trim.toIntOption.toValidNec[AppError](AppError.InvalidNumber(field, value))

  private def parseLong(field: String)(value: String): ValidationResult[Long] =
    value.trim.toLongOption.toValidNec[AppError](AppError.InvalidNumber(field, value))

  private def parseDouble(field: String)(value: String): ValidationResult[Double] =
    value.trim.toDoubleOption.toValidNec[AppError](AppError.InvalidNumber(field, value))

  private def parseFunctions(value: String): ValidationResult[List[WeightedVariation]] =
    value.split(",").toList.traverse(parseFunction)

  private def parseFunction(value: String): ValidationResult[WeightedVariation] =
    value.split(":").toList match {
      case List(name, weight) =>
        (Variation.parse(name).toValidatedNec, parseDouble("functions")(weight)).mapN(WeightedVariation.apply)
      case _ =>
        AppError.InvalidFunctionFormat(value).invalidNec
    }

  private def parseAffineParams(value: String): ValidationResult[List[AffineParams]] =
    value
      .split(",")
      .toList
      .traverse(parseDouble("affine-params"))
      .andThen(_.grouped(6).toList.traverse {
        case List(a, b, c, d, e, f) => AffineParams(a, b, c, d, e, f).validNec
        case _                      => AppError.InvalidAffineParamsFormat(value).invalidNec[AffineParams]
      })

  private def parseRaw(args: List[String]): Either[AppError, RawArgs] = {
    @tailrec
    def loop(rest: List[String], acc: RawArgs): Either[AppError, RawArgs] = rest match {
      case Nil                                                   => Right(acc)
      case ("-w" | "--width") :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(width = Some(value)))
      case ("-h" | "--height") :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(height = Some(value)))
      case ("-i" | "--iterations") :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(iterations = Some(value)))
      case ("-o" | "--output") :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(output = Some(value)))
      case "--seed" :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(seed = Some(value)))
      case ("-f" | "--functions") :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(functions = Some(value)))
      case ("-ap" | "--affine-params") :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(affineParams = Some(value)))
      case "--palette" :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(palette = Some(value)))
      case "--preset" :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(preset = Some(value)))
      case "--config" :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(config = Some(value)))
      case "--parallelism" :: value :: tail if isValue(value) =>
        loop(tail, acc.copy(parallelism = Some(value)))

      case flag :: _ if Flags.contains(flag) => Left(AppError.MissingValueAfterFlag(flag))
      case other :: _                        => Left(AppError.UnknownArgument(other))
    }
    loop(args, RawArgs.empty)
  }

  private def isValue(value: String): Boolean = !Flags.contains(value)

  private type ValidationResult[A] = ValidatedNec[AppError, A]

  private val Flags: Set[String] = Set(
    "-w",
    "--width",
    "-h",
    "--height",
    "-i",
    "--iterations",
    "-o",
    "--output",
    "--seed",
    "-f",
    "--functions",
    "-ap",
    "--affine-params",
    "--palette",
    "--preset",
    "--config",
    "--parallelism",
    "benchmark"
  )

}
