lazy val root = (project in file("."))
  .settings(
    name := "ProyectoFinalPFC",
    libraryDependencies ++= Seq(
      "org.scala-lang.modules" %% "scala-parallel-collections" % "1.2.0",
      ("com.storm-enroute" %% "scalameter-core" % "0.21").cross(CrossVersion.for3Use2_13)
    )
  )