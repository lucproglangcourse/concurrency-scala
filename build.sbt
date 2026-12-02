name := "concurrency-scala"

version := "0.1"

libraryDependencies ++= Seq(
  "com.lihaoyi"   %% "mainargs" % "0.7.8",
  "org.scalameta" %% "munit"    % "1.3.6" % Test
)

enablePlugins(JavaAppPackaging)
