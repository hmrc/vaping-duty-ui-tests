/*
 * Copyright 2023 HM Revenue & Customs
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

package uk.gov.hmrc.ui.pages.base

import org.openqa.selenium.{By, StaleElementReferenceException, WebDriver}
import org.openqa.selenium.support.ui.{ExpectedConditions, FluentWait, Wait}
import uk.gov.hmrc.selenium.component.PageObject
import uk.gov.hmrc.selenium.webdriver.Driver

import java.time.Duration

trait BasePage extends PageObject {

  def fluentWait: Wait[WebDriver] = new FluentWait[WebDriver](Driver.instance)
    .withTimeout(Duration.ofSeconds(15))
    .pollingEvery(Duration.ofMillis(500))
    .ignoring(classOf[StaleElementReferenceException])

  def waitForElementToBeVisible(element: By): Unit =
    fluentWait.until(
      ExpectedConditions.visibilityOfElementLocated(element)
    )

  protected def elementText(locator: By): String =
    normaliseText(Driver.instance.findElement(locator).getText)

  protected def normaliseText(s: String): String = s.replaceAll("\\s+", " ").trim
}
