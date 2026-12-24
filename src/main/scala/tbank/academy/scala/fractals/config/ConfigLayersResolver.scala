package tbank.academy.scala.fractals.config

import tbank.academy.scala.fractals.game.color._
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.presets.Chill
import tbank.academy.scala.fractals.variation.{Linear, WeightedVariation}

object ConfigLayersResolver {

  def resolveLayers(json: ConfigLayer, cli: ConfigLayer): ConfigLayer = {
    def presetLayer(layer: ConfigLayer): ConfigLayer = layer.preset.fold(ConfigLayer.empty)(_.configLayer)

    List(
      Chill.configLayer,
      presetLayer(json),
      json,
      presetLayer(cli),
      cli
    ).foldLeft(ConfigLayer.empty)(ConfigLayer.merge)
  }

  def toRaw(defaults: RenderConfigRaw, layer: ConfigLayer): RenderConfigRaw =
    RenderConfigRaw(
      seed = layer.seed.getOrElse(defaults.seed),
      size = Size(
        layer.width.getOrElse(defaults.size.width),
        layer.height.getOrElse(defaults.size.height),
      ),
      iterations = layer.iterations.getOrElse(defaults.iterations),
      affineParams = layer.affineParams.getOrElse(defaults.affineParams),
      functions = layer.functions.getOrElse(defaults.functions),
      outputPath = layer.output.getOrElse(defaults.outputPath),
      palette = layer.palette.getOrElse(defaults.palette),
      parallelism = layer.parallelism.getOrElse(defaults.parallelism)
    )

  val defaults: RenderConfigRaw = RenderConfigRaw(
    seed = 5L,
    size = Size(1920, 1080),
    iterations = 25000,
    affineParams = List(
      AffineParams(0.5, 0.0, -0.5, 0.0, 0.5, -0.5),
      AffineParams(0.5, 0.0, 0.5, 0.0, 0.5, -0.5),
      AffineParams(0.5, 0.0, 0.0, 0.0, 0.5, 0.5),
      AffineParams(0.6, -0.4, 0.1, 0.4, 0.6, -0.1),
    ),
    functions = List(WeightedVariation(Linear, 1.0)),
    outputPath = "result.png",
    palette = Cold,
    parallelism = 1
  )

}
