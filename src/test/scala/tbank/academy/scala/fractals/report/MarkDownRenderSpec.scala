package tbank.academy.scala.fractals.report

import cats.data.NonEmptyList
import fs2.io.file.Path
import org.scalatest.flatspec.AnyFlatSpec
import org.scalatest.matchers.should.Matchers
import tbank.academy.scala.fractals.config.{RenderConfig, Size}
import tbank.academy.scala.fractals.game.color.Warm
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.variation.{Linear, WeightedVariation}

import scala.concurrent.duration._

class MarkDownRenderSpec extends AnyFlatSpec with Matchers {

  "render" should "include worker counts, elapsed milliseconds, speedups and the PNG path" in {
    val config = RenderConfig(
      1L,
      Size(4, 2),
      2000,
      NonEmptyList.one(AffineParams(1, 0, 0, 0, 1, 0)),
      NonEmptyList.one(WeightedVariation(Linear, 1.0)),
      Path("images/benchmark-example.png"),
      Warm,
      parallelism = 1
    )

    val measurements = List(
      2 -> 3.seconds,
      4 -> 2.seconds,
      8 -> 1.second
    )

    val report = MarkDownRender.render(config, 8.seconds, measurements)
    val lines  = report.linesIterator.toList

    lines should contain("| 1 | 8000 | 1.00 |")
    lines should contain("| 2 | 3000 | 2.67 |")
    lines should contain("| 4 | 2000 | 4.00 |")
    lines should contain("| 8 | 1000 | 8.00 |")
    report should include(config.outputPath.toString)
  }

}
