package tbank.academy.scala.fractals.json

import tbank.academy.scala.fractals.models.AffineParams
import tethys.JsonReader

final case class JsonConfig(
    size: Option[JsonSize],
    iterations: Option[Int],
    output: Option[String],
    parallelism: Option[Int],
    seed: Option[Long],
    functions: Option[List[JsonFunction]],
    affineParams: Option[List[AffineParams]],
    preset: Option[String],
    palette: Option[String],
)

final case class JsonSize(width: Option[Int], height: Option[Int])

object JsonSize {

  implicit val reader: JsonReader[JsonSize] = JsonReader.builder
    .addField[Option[Int]]("width")
    .addField[Option[Int]]("height")
    .buildStrictReader(JsonSize.apply)

}

final case class JsonFunction(name: String, weight: Double)

object JsonFunction {

  implicit val reader: JsonReader[JsonFunction] = JsonReader.builder
    .addField[String]("name")
    .addField[Double]("weight")
    .buildStrictReader(JsonFunction.apply)

}

object JsonConfig {

  implicit val affineParamsReader: JsonReader[AffineParams] = JsonReader.builder
    .addField[Double]("a")
    .addField[Double]("b")
    .addField[Double]("c")
    .addField[Double]("d")
    .addField[Double]("e")
    .addField[Double]("f")
    .buildStrictReader(AffineParams.apply)

  implicit val reader: JsonReader[JsonConfig] = JsonReader.builder
    .addField[Option[JsonSize]]("size")
    .addField[Option[Int]]("iterations")
    .addField[Option[String]]("output")
    .addField[Option[Int]]("parallelism")
    .addField[Option[Long]]("seed")
    .addField[Option[List[JsonFunction]]]("functions")
    .addField[Option[List[AffineParams]]]("affineParams")
    .addField[Option[String]]("preset")
    .addField[Option[String]]("palette")
    .buildStrictReader(JsonConfig.apply)

}
