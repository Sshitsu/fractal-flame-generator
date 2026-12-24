package tbank.academy.scala.fractals.game.flame

import cats.data.NonEmptyList
import cats.effect.IO
import cats.effect.std.Random
import cats.syntax.all._
import fs2.Stream
import tbank.academy.scala.fractals.config.RenderConfig
import tbank.academy.scala.fractals.game.color.RGB
import tbank.academy.scala.fractals.game.flame.Canvas.Pixel
import tbank.academy.scala.fractals.game.flame.ChaosGame.iterateBatch
import tbank.academy.scala.fractals.models.Point
import Canvas.combineAllCanvases

object FlameGenerator {

  private val MaxBatchSize = 10000

  def generate(config: RenderConfig, colors: NonEmptyList[RGB]): IO[Map[Int, Pixel]] = for {
    generators <- getGenerators(config.seed, config.parallelism)
    iterations = divideIterations(config.iterations, config.parallelism)

    results <- generators
      .zip(iterations)
      .parTraverse { case (random, workerIterations) => runWorker(config, colors, workerIterations, random) }

    canvas = results
      .map(_.canvas)
      .reduce(combineAllCanvases)

  } yield canvas

  private def rolls(random: Random[IO], size: Int): IO[List[(Double, Double)]] =
    (random.nextDouble, random.nextDouble).tupled.replicateA(size)

  private[flame] def batchSizes(iterations: Int, batchSize: Int): List[Int] = {
    val fullBatches = List.fill(iterations / batchSize)(batchSize)
    val remainder   = iterations % batchSize

    if (remainder > 0) fullBatches :+ remainder
    else fullBatches
  }

  private def initialState(random: Random[IO]): IO[State] =
    (random.nextDouble, random.nextDouble).mapN((x, y) =>
      State(Point(x * 2 - 1, y * 2 - 1), ChaosGame.WarmUpSteps, Map.empty[Int, Pixel])
    )

  private def getGenerators(seed: Long, parallelism: Int): IO[List[Random[IO]]] =
    List
      .tabulate(parallelism)(i => seed + i)
      .traverse(Random.scalaUtilRandomSeedLong[IO])

  private[flame] def divideIterations(iterations: Int, parallelism: Int): List[Int] =
    getEqualParts(iterations, parallelism)

  private def getEqualParts(total: Int, parts: Int): List[Int] = {
    val base      = total / parts
    val remainder = total % parts

    List.tabulate(parts)(i => base + (if (i < remainder) 1 else 0))
  }

  private def runWorker(
    config: RenderConfig,
    colors: NonEmptyList[RGB],
    iterations: Int,
    random: Random[IO]
  ): IO[State] = for {
    initial <- initialState(random)
    result  <- Stream
      .emits(batchSizes(iterations, MaxBatchSize))
      .evalMap(size => rolls(random, size))
      .fold(initial)((state, batchRolls) => iterateBatch(config, colors, state, batchRolls))
      .compile
      .lastOrError
  } yield result

}
