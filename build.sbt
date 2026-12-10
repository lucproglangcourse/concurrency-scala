name := "concurrency-scala"
version := "0.1"
scalaVersion := "3.9.0"

scalacOptions ++= Seq(
  "-deprecation",
  "-feature",
  "-unchecked",
  "-language:strictEquality",
  "-Wunused:all",
  "-Wvalue-discard",
  "-Wnonunit-statement",
  "-Yexplicit-nulls",
  "-Wsafe-init",
  "-Werror",
  "-Wconf:id=E175:cat=unused:warning"
)

libraryDependencies ++= Seq(
  "com.lihaoyi"   %% "mainargs" % "0.7.8",
  "org.scalameta" %% "munit"    % "1.3.6" % Test
)

enablePlugins(JavaAppPackaging)
