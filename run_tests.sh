#!/usr/bin/env bash
set -euo pipefail
shopt -s nocasematch

# Default values
BROWSER="chrome"
ENVIRONMENT="local"
HEADLESS="true"
SECURITY_ASSESSMENT="false"
SCREENSHOTS="false"
TAGS=""

POSITIONAL_ARGS=()

while [[ $# -gt 0 ]]; do
  case $1 in
    -b|--browser)
      [[ -n "${2-}" && ! "${2}" =~ ^- ]] || { echo "Error: Missing value for $1. See --help"; exit 1; }
      BROWSER="$2"
      shift 2
      ;;
    -e|--environment)
    [[ -n "${2-}" && ! "${2}" =~ ^- ]] || { echo "Error: Missing value for $1. See --help"; exit 1; }
      ENVIRONMENT="$2"
      shift 2
      ;;
    -h|--headless)
      HEADLESS="true"
      shift 1
      ;;
    -v|--visible|--headed)
      HEADLESS="false"
      shift
      ;;
    -s|--security)
      SECURITY_ASSESSMENT="true"
      shift
      ;;
    -ss|--screenshots)
      SCREENSHOTS="true"
      shift
      ;;
    --no-screenshots)
      SCREENSHOTS="false"
      shift
      ;;
    -t|--tags)
      [[ -n "${2-}" && ! "${2}" =~ ^- ]] || { echo "Error: Missing value for $1. See --help"; exit 1; }
      TAGS="$2"
      shift 2
      ;;
    --help)
      echo "Usage: $0 [-b|--browser <chrome|firefox|edge>] [-e|--environment <local|qa|staging>] [-h|--headless] [-v|--visible] [-ss|--screenshots] [-t|--tags <tagName>]"
      echo "Examples:"
      echo "  $0 -b chrome -e local -h            # run with a headless browser (sets headless=true)"
      echo "  $0 -v, --visible, --headed          # run with a visible browser (sets headless=false)"
      echo "  $0 staging                          # auto detects environment"
      echo "  $0 firefox qa false                 # positional fallbacks (browser env headless)"
      echo "  $0 -s                               # enable security assessment"
      echo "  $0 -ss, --screenshots               # enable screenshots during test run"
      echo "  $0 --no-screenshots                 # disable screenshots"
      echo "  $0 -t CR  | CompleteReturn          # run only complete return tests"
      echo "  $0 -t CP  | ContactPreference       # run only contact preference tests"
      echo "  $0 -t EC  | EnrolmentClaim          # run only enrolment claim tests"
      echo "  $0 -t VP  | ViewPayments          # run only view payments tests"
      echo "  $0 -t CA  | CentralAssessment     # run only central assessment tests (local or staging)"
      echo "  $0 -t BI  | BtaIntegration        # run only BTA to VPD integration tests (local or staging, never on the pipeline)"
      echo "  $0 -t ALL | VapingDutyTest          # run all vaping duty tests"
      exit 0
      ;;
    -*|--*)
      echo "Unknown option: $1"
      exit 1
      ;;
    *)
      POSITIONAL_ARGS+=("$1")
      shift
      ;;
  esac
done

# ----  tag shortcuts ----
case $TAGS in
  CR)  TAGS="CompleteReturn" ;;
  CP)  TAGS="ContactPreference" ;;
  EC)  TAGS="EnrolmentClaim" ;;
  VP)  TAGS="ViewPayments" ;;
  CA)  TAGS="CentralAssessment" ;;
  BI)  TAGS="BtaIntegration" ;;
  ALL) TAGS="VapingDutyTest" ;;
esac

# ---- BTA integration tests: opt-in, local or staging only ----
# Excluded from every other run (including the Jenkins pipeline) by build.sbt unless bta.integration=true.
BTA_INTEGRATION="false"
if [[ "${TAGS}" == "BtaIntegration" ]]; then
  if [[ "${ENVIRONMENT}" != "local" && "${ENVIRONMENT}" != "staging" ]]; then
    echo "Error: BTA integration tests (-t BI) can only run against local or staging."
    exit 1
  fi
  BTA_INTEGRATION="true"
fi

# ---- Restore positionals ----
if ((${#POSITIONAL_ARGS[@]})); then
  set -- "${POSITIONAL_ARGS[@]}"
else
  set --
fi

# ---- Summary ----
echo "----------------------------------------"
echo "Running UI Tests"
echo "----------------------------------------"
echo "BROWSER     = ${BROWSER}"
echo "ENVIRONMENT = ${ENVIRONMENT}"
echo "HEADLESS    = ${HEADLESS}"
echo "ZAP         = ${SECURITY_ASSESSMENT}"
echo "SCREENSHOTS = ${SCREENSHOTS}"
echo "TAGS        = ${TAGS:-none}"
echo "BTA TESTS   = ${BTA_INTEGRATION}"
echo "----------------------------------------"

if [[ -n "${TAGS}" ]]; then
  TEST_CMD="testOnly * -- -n ${TAGS}${EXCLUDE_TAGS:+ -l ${EXCLUDE_TAGS}}"
else
  TEST_CMD="test"
fi

sbt clean \
  -Dbrowser="${BROWSER}" \
  -Denvironment="${ENVIRONMENT}" \
  -Dbrowser.option.headless="${HEADLESS}" \
  -Dzap.proxy=true \
  -Dsecurity.assessment=${SECURITY_ASSESSMENT} \
  -Dscreenshots.enabled="${SCREENSHOTS}" \
  -Dbta.integration="${BTA_INTEGRATION}" \
  "${TEST_CMD}" testReport