package tbank.academy.scala.fractals

import cats.data.NonEmptyChain
import cats.effect.std.Console
import cats.effect.{ExitCode, IO, IOApp}
import cats.syntax.all._
import tbank.academy.scala.fractals.cli.{CliParser, CliResult}
import tbank.academy.scala.fractals.config.{ConfigLayer, ConfigLayersResolver, RenderConfig}
import tbank.academy.scala.fractals.errors.AppError
import tbank.academy.scala.fractals.game.flame.{FlameGenerator, FlameGeneratorBenchmark}
import tbank.academy.scala.fractals.game.image.{PngWriter, ToneMapping}
import tbank.academy.scala.fractals.json.JsonConfigLoader

object MoodCover extends IOApp {

  override def run(args: List[String]): IO[ExitCode] = {
    val program = args match {
      case "benchmark" :: tail => CliParser.parseBenchmark(tail) match {
          case Left(errors)     => printInputErrors(errors)
          case Right(benchmark) =>
            val cli        = benchmark.renderArgs
            val cliWorkers = benchmark.workerCounts.flatMap(_.headOption)
            val renderCli  = cli.copy(layer = cli.layer.copy(parallelism = cliWorkers))

            withConfig(renderCli) { (config, jsonLayer) =>
              val workerCounts = benchmark.workerCounts
                .orElse(jsonLayer.parallelism.map(List(_)))
                .getOrElse(List(1, 2, 4, 8))

              FlameGeneratorBenchmark.run(config, workerCounts, benchmark.reportPath)
            }
        }
      case renderArgs => CliParser.parse(renderArgs) match {
          case Left(errors) => printInputErrors(errors)
          case Right(cli)   => withConfig(cli)((config, _) => render(config))
        }
    }

    program.handleErrorWith(error => Console[IO].errorln(s"Error: ${error.getMessage}").as(ExitCode.Error))

  }

  private def withConfig(cli: CliResult)(action: (RenderConfig, ConfigLayer) => IO[Unit]): IO[ExitCode] = {
    val loadJson = cli.configPath.fold(
      IO.pure(ConfigLayer.empty.asRight[NonEmptyChain[AppError]])
    )(JsonConfigLoader.load)

    loadJson.flatMap {
      case Left(errors)     => printInputErrors(errors)
      case Right(jsonLayer) =>
        val merged = ConfigLayersResolver.resolveLayers(jsonLayer, cli.layer)
        val raw    = ConfigLayersResolver.toRaw(ConfigLayersResolver.defaults, merged)

        RenderConfig.validate(raw).toEither match {
          case Left(errors)  => printInputErrors(errors)
          case Right(config) => action(config, jsonLayer).as(ExitCode.Success)
        }
    }
  }

  private def render(config: RenderConfig): IO[Unit] =
    for {
      _ <- Console[IO].println(
        s"Rendering ${config.size.width}x${config.size.height}, " +
          s"${config.iterations} iterations, seed ${config.seed}, palette ${config.palette.name}"
      )
      canvas <- FlameGenerator.generate(config, config.palette.colors)
      _      <- Console[IO].println(s"Chaos game finished: ${canvas.size} pixels hit")
      pixels = ToneMapping.develop(canvas, config.size)
      _ <- PngWriter.write(pixels, config.size, config.outputPath)
      _ <- Console[IO].println(s"Saved to ${config.outputPath}")
    } yield ()

  private def printInputErrors(errors: NonEmptyChain[AppError]): IO[ExitCode] =
    errors.toChain.foldLeft(
      IO.unit
    )((printed, error) => printed.flatMap(_ => Console[IO].errorln(error.message))).as(ExitCode(2))

}
