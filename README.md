**This is the template README. Please update this with project specific content.**

# vaping-duty-ui-tests

Vaping Duty UI journey tests.

## Pre-requisites

### Services

Start Mongo Docker container as follows:

```bash
docker run --rm -d -p 27017:27017 --name mongo percona/percona-server-mongodb:6.0
```

Start `VAPING_DUTY` services as follows:

```bash
sm2 --start VAPING_DUTY_ALL
```

## Tests

To run the full set of UI tests:
#### Default (chrome, local, headless browser)
```
./run_tests.sh
```

* Argument `<browser>` must be `chrome`, `edge`, or `firefox`  set using `-b` or `--browser`.
* Argument `<environment>` must be `local`, `qa` or `staging` set using `-e` or `--environment`.
* Argument `<headless>` must be  `-h` or `--headless` no value required.
* Argument `<Visible>` must be  `-v` or `--visible` or `--headed` no value required.

#### Run visible Chrome browser in QA environment
```
./run_tests.sh -b chrome -e qa -v
```
### BTA integration tests (local and staging only)

`BtaIntegrationSpecs` checks the Vaping Products Duty card on Business Tax Account (BTA) for every obligations stub
scenario, then follows the card into VPD. BTA is not our service and has its own pipeline, so these tests are for our
own integration checks only:

* They are **excluded from every run by default**, including `./run_tests.sh`, `./run_tests.sh -s`, `-t ALL` and the
  Jenkins pipeline (`build.sbt` adds `-l BtaIntegration` unless `-Dbta.integration=true` is set).
* They only run with `-t BI`, against `local` or `staging`. Scenarios are set through the vaping-duty-frontend
  test-only route `/vaping-duty/test-only/obligations/:vpdId/scenario/:scenario`, which is available on both.

Locally, start the stack with BTA (port 9020) and the test-only routers for vaping-duty-frontend and vaping-duty-stubs.

```bash
./run_tests.sh -t BI
```

```bash
./run_tests.sh -t BI -e staging
```

Known issue: scenarios with 1 due return and 1 or more overdue returns are tagged `BtaKnownIssue` and currently fail
on both environments (BTA shows "We are temporarily unable to display your Vaping Products Duty details"). To leave
them out:

```bash
EXCLUDE_TAGS=BtaKnownIssue ./run_tests.sh -t BI
```

### Accessibility Tests

This project uses the HMRC ui-test-runner, which automatically executes accessibility checks.

### Accessibility Report Output

When tests complete, an accessibility assessment report is generated automatically.
A typical console output may look like:
```
[info] Accessibility assessment: 0 violations found
[warn] Accessibility assessment: filtered out 4 violations
[success] Wrote accessibility assessment report to file:///.../target/test-reports/accessibility-assessment/html-report/index.html
```
The full report (HTML format) is saved in:
```
target/test-reports/accessibility-assessment/html-report/index.html
```
### Security (DAST) Tests
This project also supports Dynamic Application Security Testing (DAST) using the HMRC dast-config-manager, which runs an automated ZAP security assessment during the UI tests.

### Running Tests with ZAP Enabled
To start DAST / ZAP setup:
open a new terminal and run this command
```
cd dast-config-manager
make local-zap-running
```

To stop local ZAP container (run from root of `dast-config manager` repository)

   ```bash
   make local-zap-stop
   ```

Example:
```
./run_tests.sh -e qa -s
```


#### Running ZAP Tests locally
```
./run_zap_tests.sh
```

## Scalafmt


Check all project files are formatted as expected as follows:

```bash
sbt scalafmtCheckAll scalafmtCheck
```

Format `*.sbt` and `project/*.scala` files as follows:

```bash
sbt scalafmtSbt
```

Format all project files as follows:

```bash
sbt scalafmtAll
```

## License

This code is open source software licensed under the [Apache 2.0 License]("http://www.apache.org/licenses/LICENSE-2.0.html").
