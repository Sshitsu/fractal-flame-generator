package tbank.academy.scala.fractals.errors

import tbank.academy.scala.fractals.models.AffineParams

sealed trait AppError {
  def message: String
}

object AppError {

  final case class UnknownFunctionName(name: String) extends AppError {
    override def message: String = s"Wrong input. unknown function name: $name"
  }

  final case class EmptyListOfAffineParams() extends AppError {
    override def message: String = "Wrong input. affineParams should not be empty"
  }

  final case class EmptyListOfFunctions() extends AppError {

    override def message: String = "Wrong input. functions should not be empty"
  }

  final case class InvalidOutputExtension(output: String) extends AppError {
    override def message: String = s"Wrong input: 'output' must end with .png, got '$output'"
  }

  final case class InvalidOutputPath(output: String) extends AppError {
    override def message: String = s"Wrong input: 'output' is not a valid path: '$output'"
  }

  final case class InvalidWeight(function: String, weight: Double) extends AppError {

    override def message: String =
      s"Wrong input: weight of '$function' must be positive and finite, got $weight"

  }

  final case class NonFiniteAffineParams(params: AffineParams) extends AppError {
    override def message: String = s"Wrong input: all 'affineParams' must be finite numbers, got $params"
  }

  final case class NonPositiveValue(field: String, value: Long) extends AppError {
    override def message: String = s"Wrong input: '$field' must be positive, got $value"
  }

  final case class ImageTooLarge(width: Int, height: Int, maxPixels: Long) extends AppError {

    override def message: String =
      s"Wrong input: image ${width}x$height is too large, max $maxPixels pixels"

  }

  final case class UnknownPalette(palette: String) extends AppError {

    override def message: String = s"Wrong input. Unknown palette: $palette"
  }

  final case class UnknownArgument(arg: String) extends AppError {
    override def message: String = s"Wrong input. Unknown argument: $arg"

  }

  final case class MissingValueAfterFlag(flag: String) extends AppError {
    override def message: String = s"Wrong input. flag without value: $flag"
  }

  final case class InvalidNumber(field: String, value: String) extends AppError {

    override def message: String = s"Wrong input. $field must be number, got $value"
  }

  final case class InvalidFunctionFormat(value: String) extends AppError {
    override def message: String = s"Wrong input. invalid function format $value"
  }

  final case class InvalidAffineParamsFormat(value: String) extends AppError {

    override def message: String = s"Wrong input. invalid affine params format $value"
  }

  final case class UnknownPreset(preset: String) extends AppError {

    override def message: String = s"Wrong input. unknown preset $preset"
  }

  final case class ConfigReadError(path: String) extends AppError {

    override def message: String = s"Wrong input: cannot read config file $path"
  }

  final case class InvalidJson(json: String) extends AppError {

    override def message: String = s"Wrong input. invalid JSON config content $json"
  }

  final case class MissingBenchmarkOption(flag: String) extends AppError {
    override def message: String = s"Wrong input: benchmark requires $flag"
  }

}
