package tbank.academy.scala.fractals.report

import cats.effect.IO
import cats.implicits.toFoldableOps
import fs2._
import fs2.io.file.{Files, Path}

object MarkDownReportWriter {

  def write(report: String, reportPath: Path): IO[Unit] =
    for {
      _ <- reportPath.parent.traverse_(Files[IO].createDirectories)
      _ <- Stream
        .emit(report)
        .through(Files[IO].writeUtf8(reportPath))
        .compile
        .drain
    } yield ()

}
