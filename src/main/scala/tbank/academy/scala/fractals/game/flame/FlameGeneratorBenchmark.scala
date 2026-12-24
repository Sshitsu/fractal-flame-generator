package tbank.academy.scala.fractals.game.flame

import cats.effect.IO
import cats.implicits._
import fs2.io.file.Path
import tbank.academy.scala.fractals.config.RenderConfig
import tbank.academy.scala.fractals.game.image.{PngWriter, ToneMapping}
import tbank.academy.scala.fractals.report._

object FlameGeneratorBenchmark {

  def run(config: RenderConfig, workerCounts: List[Int], reportPath: Path): IO[Unit] = {
    val baseLineConfig = config.copy(parallelism = 1)
    val otherCounts    = workerCounts.distinct.filterNot(_ == 1)

    for {
      baseline <- FlameGenerator.generate(baseLineConfig, config.palette.colors).timed
      (baseLineTime, baseLineCanvas) = baseline

      measurements <- otherCounts.traverse { workersCount =>
        val runConfig = config.copy(parallelism = workersCount)

        FlameGenerator.generate(runConfig, config.palette.colors)
          .timed
          .map { case (time, _) => (workersCount, time) }
      }

      pixels = ToneMapping.develop(baseLineCanvas, config.size)
      _ <- PngWriter.write(pixels, config.size, config.outputPath)

      report = MarkDownRender.render(config, baseLineTime, measurements)
      _ <- MarkDownReportWriter.write(report, reportPath)
    } yield ()
  }

}
