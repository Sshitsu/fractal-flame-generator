package tbank.academy.scala.fractals.json

import cats.data._
import cats.effect.IO
import cats.syntax.all._
import fs2.io.file._
import tbank.academy.scala.fractals.config.ConfigLayer
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.game.color.Palette
import tbank.academy.scala.fractals.presets.Preset
import tbank.academy.scala.fractals.variation.{Variation, WeightedVariation}
import tethys._
import tethys.jackson._

object JsonConfigLoader {

  private type ValidationResult[A] = ValidatedNec[AppError, A]

  def load(path: String): IO[Either[NonEmptyChain[AppError], ConfigLayer]] =
    IO.defer(Files[IO].readUtf8(Path(path)).compile.string).attempt.map { read =>
      read
        .leftMap(_ => NonEmptyChain.one[AppError](AppError.ConfigReadError(path)))
        .flatMap(parse)
    }

  private[json] def parse(content: String): Either[NonEmptyChain[AppError], ConfigLayer] =
    content
      .jsonAs[JsonConfig]
      .leftMap(error => NonEmptyChain.one[AppError](AppError.InvalidJson(error.getMessage)))
      .flatMap(json => toLayer(json).toEither)

  private def toLayer(json: JsonConfig): ValidationResult[ConfigLayer] = (
    json.size.flatMap(_.width).validNec[AppError],
    json.size.flatMap(_.height).validNec[AppError],
    json.iterations.validNec[AppError],
    json.seed.validNec[AppError],
    json.functions.traverse(_.traverse(toWeightedVariation)),
    json.affineParams.validNec[AppError],
    json.palette.traverse(name => Palette.parse(name).toValidatedNec),
    json.parallelism.validNec[AppError],
    json.preset.traverse(name => Preset.parse(name).toValidatedNec),
    json.output.validNec[AppError],
  ).mapN(ConfigLayer.apply)

  private def toWeightedVariation(function: JsonFunction): ValidationResult[WeightedVariation] =
    Variation.parse(function.name).toValidatedNec.map(variation => WeightedVariation(variation, function.weight))

}
