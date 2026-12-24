import sbt.*

object Dependencies {

  val kindProjector = ("org.typelevel" %% "kind-projector"     % "0.13.4").cross(CrossVersion.full)
  val bmFor         = "com.olegpy"     %% "better-monadic-for" % "0.3.1"

  val catsEffect = "org.typelevel" %% "cats-effect" % "3.7.1"

  object fs2 {

    val fs2Core = "co.fs2" %% "fs2-core" % "3.16.0"
    val fs2IO   = "co.fs2" %% "fs2-io"   % "3.16.0"

  }

  object client {

    val version = "4.0.25"

    val cats   = "com.softwaremill.sttp.client4" %% "cats"        % version
    val tethys = "com.softwaremill.sttp.client4" %% "tethys-json" % version

  }

  object tethys {

    val version = "0.29.7"

    val jackson    = "com.tethys-json" %% "tethys-jackson213" % version
    val derivation = "com.tethys-json" %% "tethys-derivation" % version

  }

  // tests
  val scalaTest   = "org.scalatest" %% "scalatest"                     % "3.2.20"
  val catsLaws    = "org.typelevel" %% "cats-laws"                     % "2.12.0"
  val discipline  = "org.typelevel" %% "discipline-scalatest"          % "2.3.0"
  val catsTest    = "org.typelevel" %% "cats-effect-testing-scalatest" % "1.8.0"
  val catsTestkit = "org.typelevel" %% "cats-effect-testkit"           % "3.7.0"
  val weaver      = "org.typelevel" %% "weaver-cats"                   % "0.13.0"

}
