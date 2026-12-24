package tbank.academy.scala.fractals.config

import cats.data.{NonEmptyList, Validated, ValidatedNec}
import cats.syntax.all._
import fs2.io.file.Path
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.game.color.Palette
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.variation.WeightedVariation

final case class RenderConfig(
    seed: Long,
    size: Size,
    iterations: Int,
    affineParams: NonEmptyList[AffineParams],
    functions: NonEmptyList[WeightedVariation],
    outputPath: Path,
    palette: Palette,
    parallelism: Int
)

final case class RenderConfigRaw(
    seed: Long,
    size: Size,
    iterations: Int,
    affineParams: List[AffineParams],
    functions: List[WeightedVariation],
    outputPath: String,
    palette: Palette,
    parallelism: Int
)

object RenderConfig {

  def validate(raw: RenderConfigRaw): ValidationResult[RenderConfig] =
    (
      raw.seed.validNec,
      validateSize(raw.size),
      validateIterations(raw.iterations),
      validateAffineParams(raw.affineParams),
      validateFunctions(raw.functions),
      validateOutput(raw.outputPath),
      raw.palette.validNec[AppError],
      validateParallelism(raw.parallelism)
    ).mapN(RenderConfig.apply)

  val MaxPixels: Long = 100_000_000L

  private type ValidationResult[A] = ValidatedNec[AppError, A]

  private def validatePositive(field: String, value: Int): ValidationResult[Int] =
    Validated.condNec(value > 0, value, AppError.NonPositiveValue(field, value.toLong))

  private def validateSize(size: Size): ValidationResult[Size] =
    (validatePositive("width", size.width), validatePositive("height", size.height))
      .mapN(Size.apply)
      .andThen(validatePixelCount)

  private def validateIterations(i: Int): ValidationResult[Int] = validatePositive("iterations", i)

  private def validateParallelism(parallelism: Int): ValidationResult[Int] =
    validatePositive("parallelism", parallelism)

  private def validatePixelCount(size: Size): ValidationResult[Size] =
    Validated.condNec(
      size.width.toLong * size.height <= MaxPixels,
      size,
      AppError.ImageTooLarge(size.width, size.height, MaxPixels),
    )

  private def validateAffineParams(params: List[AffineParams]): ValidationResult[NonEmptyList[AffineParams]] =
    NonEmptyList
      .fromList(params)
      .toValidNec(AppError.EmptyListOfAffineParams())
      .andThen(_.traverse(validateAffine))

  private def validateAffine(params: AffineParams): ValidationResult[AffineParams] =
    Validated.condNec(
      List(params.a, params.b, params.c, params.d, params.e, params.f).forall(isFinite),
      params,
      AppError.NonFiniteAffineParams(params),
    )

  private def validateFunctions(functions: List[WeightedVariation]): ValidationResult[NonEmptyList[WeightedVariation]] =
    NonEmptyList
      .fromList(functions)
      .toValidNec(AppError.EmptyListOfFunctions())
      .andThen(_.traverse(validateWeight))

  private def validateOutput(output: String): ValidationResult[Path] =
    validatePngExtension(output).andThen(parsePath)

  private[fractals] def parsePath(output: String): ValidationResult[Path] =
    Validated
      .catchNonFatal(Path(output))
      .leftMap(_ => AppError.InvalidOutputPath(output))
      .toValidatedNec

  private def validatePngExtension(output: String): ValidationResult[String] =
    Validated.condNec(output.toLowerCase.endsWith(".png"), output, AppError.InvalidOutputExtension(output))

  private def validateWeight(function: WeightedVariation): ValidationResult[WeightedVariation] =
    Validated.condNec(
      isFinite(function.weight) && function.weight > 0,
      function,
      AppError.InvalidWeight(function.variation.name, function.weight),
    )

  private def isFinite(value: Double): Boolean = !value.isNaN && !value.isInfinity

}

final case class Size(width: Int, height: Int)
