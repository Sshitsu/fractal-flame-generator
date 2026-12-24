package tbank.academy.scala.fractals.config

import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import tbank.academy.scala.fractals.presets._
import tbank.academy.scala.fractals.variation._

class ConfigLayersResolverSpec extends AnyFlatSpec with Matchers {

  private def resolve(json: ConfigLayer, cli: ConfigLayer): RenderConfigRaw =
    ConfigLayersResolver.toRaw(ConfigLayersResolver.defaults, ConfigLayersResolver.resolveLayers(json, cli))

  "merge" should "ignore empty layer" in {
    val layer = ConfigLayer.empty.copy(width = Some(800), iterations = Some(100))

    ConfigLayer.merge(ConfigLayer.empty, layer) shouldBe layer
    ConfigLayer.merge(layer, ConfigLayer.empty) shouldBe layer
  }

  "resolve" should "use defaults with the chill preset when there are not other layers" in {
    val raw = resolve(ConfigLayer.empty, ConfigLayer.empty)

    Some(raw.iterations) shouldBe Chill.configLayer.iterations
    Some(raw.palette) shouldBe Chill.configLayer.palette
    Some(raw.functions) shouldBe Chill.configLayer.functions
    raw.seed shouldBe ConfigLayersResolver.defaults.seed
    raw.affineParams shouldBe ConfigLayersResolver.defaults.affineParams
    raw.outputPath shouldBe ConfigLayersResolver.defaults.outputPath
  }

  it should "use CLI args over JSON" in {
    val json = ConfigLayer.empty.copy(parallelism = Some(2), seed = Some(1L))
    val cli  = ConfigLayer.empty.copy(parallelism = Some(4))

    val layer = ConfigLayersResolver.resolveLayers(json, cli)

    layer.parallelism shouldBe Some(4)
    layer.seed shouldBe Some(1L)
  }

  it should "use  JSON field over the JSON preset field" in {
    val json = ConfigLayer.empty.copy(preset = Some(Party), iterations = Some(100))

    val raw = resolve(json, ConfigLayer.empty)

    raw.iterations shouldBe 100
    Some(raw.palette) shouldBe Party.configLayer.palette
  }

  it should "use CLI preset over JSON fields" in {
    val json = ConfigLayer.empty.copy(iterations = Some(100))
    val cli  = ConfigLayer.empty.copy(preset = Some(Party))

    Some(resolve(json, cli).iterations) shouldBe Party.configLayer.iterations
  }

  it should "use CLI field over the CLI preset field" in {
    val cli = ConfigLayer.empty.copy(preset = Some(Party), width = Some(800))

    val raw = resolve(ConfigLayer.empty, cli)

    raw.size.width shouldBe 800
    Some(raw.size.height) shouldBe Party.configLayer.height
  }

  it should "use only upper List of arguments instead of merging them" in {
    val json =
      ConfigLayer.empty.copy(functions = Some(List(WeightedVariation(Swirl, 1.0), WeightedVariation(Linear, 0.5))))
    val cli = ConfigLayer.empty.copy(functions = Some(List(WeightedVariation(Linear, 2.0))))

    resolve(json, cli).functions shouldBe List(WeightedVariation(Linear, 2.0))
  }

}
