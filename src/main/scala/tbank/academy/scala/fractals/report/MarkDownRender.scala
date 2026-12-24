package tbank.academy.scala.fractals.report

import tbank.academy.scala.fractals.config.RenderConfig

import java.util.Locale
import scala.concurrent.duration.FiniteDuration

object MarkDownRender {

  def render(config: RenderConfig, baseLineTime: FiniteDuration, measurements: List[(Int, FiniteDuration)]): String = {
    val baselineRow = s"| 1 | ${baseLineTime.toMillis} | 1.00 |"

    val rows = measurements.map { case (workers, elapsed) =>
      val speedup =
        if (elapsed.toNanos == 0L) "N/A"
        else "%.2f".formatLocal(Locale.ROOT, baseLineTime.toNanos.toDouble / elapsed.toNanos)

      s"| $workers | ${elapsed.toMillis} | $speedup |"
    }

    val table = (baselineRow :: rows).mkString("\n")

    s"""^# Benchmark
        ^
        ^## Параметры рендера
        ^
        ^| Параметр | Значение |
        ^|:---------|:---------|
        ^| Размер изображения | ${config.size.width} × ${config.size.height} |
        ^| Итерации | ${config.iterations} |
        ^| Seed | ${config.seed} |
        ^| Палитра | ${config.palette.name} |
        ^| Функции | ${config.functions.toList.mkString(", ")} |
        ^| Аффинные параметры | ${config.affineParams.toList.mkString(", ")} |
        ^| PNG для одного воркера | `${config.outputPath}` |
        ^
        ^## Результаты замеров
        ^
        ^| Воркеры | Время, мс | Ускорение |
        ^|--------:|----------:|----------:|
        ^$table
        ^""".stripMargin('^')
  }

}
