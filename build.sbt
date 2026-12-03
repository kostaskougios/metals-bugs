val scala3Version = "3.10.1"

ThisBuild / version      := "0.1-SNAPSHOT"
ThisBuild / organization := "io.github.kostaskougios"

ThisBuild / scalaVersion := scala3Version

ThisBuild / scalacOptions ++= Seq(
  "-unchecked",
  "-feature",
  "-deprecation",
  "-Wunused:all",
  "-Xmax-inlines",
  "128",
  "-explain-cyclic"
)

ThisBuild / semanticdbEnabled                              := true
ThisBuild / scalafixDependencies += "com.github.liancheng" %% "organize-imports" % "0.6.0"
ThisBuild / scalafixOnCompile                              := true

val GodotVersion = "0.13.1-4.4.1"

/** NOTE: run updateClasspathFile whenever the classpath changes
  */
val Godot               = Seq(
  "com.utopia-rise" % "godot-internal-library-release"  % GodotVersion,
  "com.utopia-rise" % "godot-core-library-release"      % GodotVersion,
  "com.utopia-rise" % "godot-api-library-release"       % GodotVersion,
  "com.utopia-rise" % "godot-extension-library-release" % GodotVersion,
  "com.utopia-rise" % "godot-kotlin-symbol-processor"   % GodotVersion
)
val ScalaTest           = "org.scalatest"                 %% "scalatest"                  % "3.2.19" % Test
val ScalaMock           = "org.scalamock"                 %% "scalamock"                  % "7.4.1"  % Test
val Logback             = "ch.qos.logback"                 % "logback-classic"            % "1.5.18"
val Slf4j               = "org.slf4j"                      % "slf4j-api"                  % "2.0.17"
val CommonsMath3        = "org.apache.commons"             % "commons-math3"              % "3.6.1"
val CommonsIO           = "commons-io"                     % "commons-io"                 % "2.20.0"
val Monocle             = Seq(
  "dev.optics" %% "monocle-core"  % "3.3.0",
  "dev.optics" %% "monocle-macro" % "3.3.0"
)
val OsLib               = "com.lihaoyi"                   %% "os-lib"                     % "0.11.4"
val SttpClient3         = "com.softwaremill.sttp.client3" %% "core"                       % "3.10.3"
val ParallelCollections = "org.scala-lang.modules"        %% "scala-parallel-collections" % "1.2.0"
val PPrint              = "com.lihaoyi"                   %% "pprint"                     % "0.9.3"
val Autowire            = "com.softwaremill.macwire"      %% "macros"                     % "2.6.6"  % "provided"
val JOML                = "org.joml"                       % "joml"                       % "1.10.8"
val Layoutz             = "xyz.matthieucourt"             %% "layoutz"                    % "0.1.0"
val Ox                  = "com.softwaremill.ox"           %% "core"                       % "1.0.0"

val commonSettings = Seq(
  // Set some defaults for all modules.
  // -Duser.dir , set it to the project root so that assets are locatable.
  javaOptions ++= Seq("-Xss32m", s"-Duser.dir=${baseDirectory.value.getParentFile.getAbsolutePath}")
)

lazy val root = project
  .in(file("."))
  .aggregate(
    lib,
    `easygame-model`,
    `world-model`
  )

lazy val lib = project
  .settings(
    commonSettings,
    libraryDependencies ++= Seq(
      ScalaTest,
      Logback,
      CommonsIO,
      Slf4j,
      ParallelCollections,
      PPrint,
      Autowire,
      Layoutz
    ) ++ Monocle
  )

lazy val `easygame-model` = project
  .settings(
    commonSettings,
    libraryDependencies ++= Seq(ScalaTest, Autowire, CommonsMath3) ++ Godot
  )
  .dependsOn(lib % "compile->compile; test->test")

lazy val `world-model` = project
  .settings(
    commonSettings,
    libraryDependencies ++= Seq(CommonsMath3, ScalaTest, Autowire)
  )
  .dependsOn(`easygame-model` % "compile->compile; test->test", lib % "compile->compile; test->test")
