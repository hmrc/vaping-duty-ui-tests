/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.ui.specs

import org.scalactic.source
import org.scalatest.featurespec.AnyFeatureSpec
import org.scalatest.matchers.should.Matchers
import org.scalatest.{BeforeAndAfterEach, GivenWhenThen, Outcome}
import uk.gov.hmrc.selenium.webdriver.{Browser, ScreenshotOnFailure}
import uk.gov.hmrc.ui.utils.{PageCapture, StepLogger}

trait BaseSpec
    extends AnyFeatureSpec
    with GivenWhenThen
    with Matchers
    with BeforeAndAfterEach
    with Browser
    with ScreenshotOnFailure {

  private val stepLogger = new StepLogger(getClass.getSimpleName)

  // Every Given/When/Then/And is recorded with its spec file line, so a failure
  // can say exactly which step broke. The steps still go to the ScalaTest report.
  override def Given(message: String)(implicit pos: source.Position): Unit = {
    stepLogger.step("Given", message, pos)
    super.Given(message)
  }

  override def When(message: String)(implicit pos: source.Position): Unit = {
    stepLogger.step("When", message, pos)
    super.When(message)
  }

  override def Then(message: String)(implicit pos: source.Position): Unit = {
    stepLogger.step("Then", message, pos)
    super.Then(message)
  }

  override def And(message: String)(implicit pos: source.Position): Unit = {
    stepLogger.step("And", message, pos)
    super.And(message)
  }

  // beforeEach/afterEach wrap withFixture, so the browser is still open here
  // and the failure report can read the current page.
  override def withFixture(test: NoArgTest): Outcome = {
    PageCapture.startTest(test.name)
    stepLogger.startScenario(test.name)
    stepLogger.finishScenario(super.withFixture(test))
  }

  override def beforeEach(): Unit =
    startBrowser()

  override def afterEach(): Unit =
    quitBrowser()

}
