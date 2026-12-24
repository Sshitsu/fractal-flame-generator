package tbank.academy.scala.fractals.config

import tbank.academy.scala.fractals.game.color.Palette
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.presets.Preset
import tbank.academy.scala.fractals.variation.WeightedVariation

final case class ConfigLayer(
    width: Option[Int],
    height: Option[Int],
    iterations: Option[Int],
    seed: Option[Long],
    functions: Option[List[WeightedVariation]],
    affineParams: Option[List[AffineParams]],
    palette: Option[Palette],
    parallelism: Option[Int],
    preset: Option[Preset],
    output: Option[String]
)

object ConfigLayer {

  val empty: ConfigLayer = ConfigLayer(None, None, None, None, None, None, None, None, None, None)

  def merge(down: ConfigLayer, up: ConfigLayer): ConfigLayer = ConfigLayer(
    width = up.width.orElse(down.width),
    height = up.height.orElse(down.height),
    iterations = up.iterations.orElse(down.iterations),
    seed = up.seed.orElse(down.seed),
    functions = up.functions.orElse(down.functions),
    affineParams = up.affineParams.orElse(down.affineParams),
    palette = up.palette.orElse(down.palette),
    parallelism = up.parallelism.orElse(down.parallelism),
    preset = up.preset.orElse(down.preset),
    output = up.output.orElse(down.output)
  )

}
