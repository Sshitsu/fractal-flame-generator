import Dependencies.*
import org.typelevel.scalacoptions.{ScalaVersion, ScalacOption, ScalacOptions}

ThisBuild / scalaVersion                                  := "2.13.18"
ThisBuild / version                                       := "0.1.0-SNAPSHOT"
ThisBuild / scalafixDependencies += "org.typelevel"       %% "typelevel-scalafix" % "0.5.0"
ThisBuild / scalafixDependencies += "com.github.vovapolu" %% "scaluzzi"           % "0.1.23"
ThisBuild / semanticdbEnabled                             := true
// explicitly set the version of semanticdb, because by default it's `4.9.9` which is not supports scala `2.13.18`
ThisBuild / semanticdbVersion := scalafixSemanticdb("4.15.2").revision

lazy val root = (project in file("."))
  .settings(
    name        := "fractal-flame-generator",
    Test / fork := true,
    libraryDependencies ++= List(
      catsEffect,
      client.cats,
      client.tethys,
      tethys.jackson,
      tethys.derivation,
      fs2.fs2Core,
      fs2.fs2IO,
      catsLaws    % Test,
      discipline  % Test,
      scalaTest   % Test,
      catsTest    % Test,
      catsTestkit % Test,
      weaver      % Test,
    ),
    tpolecatExcludeOptions += ScalacOptions.warnNonUnitStatement,
    Test / tpolecatExcludeOptions ++= ScalacOptions.fatalWarningOptions,
    tpolecatScalacOptions += ScalacOption(
      "-Wconf:cat=lint-infer-any&msg=kind-polymorphic:s",
      _.isBetween(ScalaVersion.V2_13_0, ScalaVersion.V3_0_0),
    ),
    addCompilerPlugin(Dependencies.kindProjector),
    addCompilerPlugin(Dependencies.bmFor),
  )
