import sbtassembly.AssemblyPlugin.autoImport._
import sbtassembly.{MergeStrategy, PathList}

ThisBuild / version := "0.1.0-SNAPSHOT"
ThisBuild / scalaVersion := "3.3.6"

lazy val root = (project in file("."))
  .settings(
    name := "ciudadela-futuro",
    libraryDependencies ++= Seq(
      "org.typelevel" %% "cats-effect"         % "3.6.3",
      "org.http4s"    %% "http4s-ember-server" % "0.23.30",
      "org.http4s"    %% "http4s-dsl"          % "0.23.30",
      "org.http4s"    %% "http4s-circe"        % "0.23.30",
      "io.circe"      %% "circe-core"          % "0.14.14",
      "io.circe"      %% "circe-generic"       % "0.14.14",
      "io.circe"      %% "circe-parser"        % "0.14.14"
    ),
    Compile / mainClass := Some("city.Main"),
    assemblyMergeStrategy := {
      case PathList("META-INF", _ @ _*) => MergeStrategy.discard
      case _                            => MergeStrategy.first
    }
  )