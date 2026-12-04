lazy val root = (project in file("."))
  .settings(
    name := "vaping-duty-ui-tests",
    version := "0.1.0",
    scalaVersion := "3.3.6",
    libraryDependencies ++= Dependencies.test,
    // BTA integration tests (BtaIntegrationSpecs) run on local or staging only, never on the VPD pipeline.
    // They only run when explicitly requested with -Dbta.integration=true (./run_tests.sh -t BI).
    Test / testOptions ++= {
      if (sys.props.get("bta.integration").contains("true")) Nil
      else Seq(Tests.Argument(TestFrameworks.ScalaTest, "-l", "BtaIntegration"))
    },
    (Compile / compile) := ((Compile / compile) dependsOn (Compile / scalafmtSbtCheck, Compile / scalafmtCheckAll)).value
  )
  .disablePlugins(JUnitXmlReportPlugin)
