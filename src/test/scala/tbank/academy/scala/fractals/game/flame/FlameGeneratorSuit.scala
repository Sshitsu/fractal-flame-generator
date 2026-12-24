package tbank.academy.scala.fractals.game.flame

import cats.data.NonEmptyList
import cats.syntax.all._
import fs2.io.file.Path
import tbank.academy.scala.fractals.config.{RenderConfig, Size}
import tbank.academy.scala.fractals.game.color.{RGB, Warm}
import tbank.academy.scala.fractals.models.AffineParams
import tbank.academy.scala.fractals.variation.{Linear, WeightedVariation}
import weaver.SimpleIOSuite

object FlameGeneratorSuit extends SimpleIOSuite {

  private val colors = NonEmptyList.of(RGB.Red, RGB.Orange)

  private val config = RenderConfig(
    1L,
    Size(4, 2),
    2000,
    NonEmptyList.one(AffineParams(1, 0, 0, 0, 1, 0)),
    NonEmptyList.one(WeightedVariation(Linear, 1.0)),
    Path("test.png"),
    Warm,
    parallelism = 1
  )

  private val config1 = RenderConfig(
    25121L,
    Size(4, 2),
    2000,
    NonEmptyList.one(AffineParams(1, 0, 0, 0, 1, 0)),
    NonEmptyList.one(WeightedVariation(Linear, 1.0)),
    Path("test.png"),
    Warm,
    parallelism = 1
  )

  test("same config and seed produce the same canvas and parallelism = 1") {
    (FlameGenerator.generate(config, colors), FlameGenerator.generate(config, colors)).mapN { (first, second) =>
      expect(first == second)
    }
  }

  test("different seeds produce different canvas") {
    (FlameGenerator.generate(config, colors), FlameGenerator.generate(config1, colors)).mapN { (first, second) =>
      expect(first != second)
    }
  }

  test("canvas is not empty and every index is inside the image") {
    FlameGenerator.generate(config, colors).map { canvas =>
      expect(canvas.nonEmpty) and
        expect(canvas.keys.forall(index => index >= 0 && index < config.size.width * config.size.height))
    }
  }

  test("total hits do not exceed iterations") {
    FlameGenerator.generate(config, colors).map { canvas =>
      val totalHits = canvas.values.map(_.hits).sum
      expect(totalHits > 0L) and expect(totalHits <= config.iterations.toLong)
    }
  }

  pureTest("batch sizes sum up to iterations, including the remainder") {
    expect(FlameGenerator.batchSizes(25000, 10000) == List(10000, 10000, 5000)) and
      expect(FlameGenerator.batchSizes(20000, 10000) == List(10000, 10000)) and
      expect(FlameGenerator.batchSizes(2500, 10000) == List(2500)) and
      expect(FlameGenerator.batchSizes(12345, 1000).sum == 12345)
  }

  pureTest("divide iterations work correctly for odd numbers of workers") {
    expect(FlameGenerator.divideIterations(2000, 3) == List(667, 667, 666))
  }

  test("same config, parallelism and seed produce the same canvas and parallelism > 0") {
    (
      FlameGenerator.generate(config.copy(parallelism = 4), colors),
      FlameGenerator.generate(config.copy(parallelism = 4), colors)
    ).mapN {
      (first, second) => expect(first == second)
    }
  }

  test("when parallelism are the same but seed is different produce different canvas") {
    (
      FlameGenerator.generate(config.copy(parallelism = 4, seed = 123L), colors),
      FlameGenerator.generate(config.copy(parallelism = 4), colors)
    ).mapN {
      (first, second) => expect(first == second)
    }
  }

  pureTest("workers receive zero iterations when there are more workers than iterations") {
    expect(FlameGenerator.divideIterations(2, 4) == List(1, 1, 0, 0))
  }

}
