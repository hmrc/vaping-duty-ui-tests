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

package uk.gov.hmrc.ui.pages.bta

import org.openqa.selenium.By

object BtaLocators {

  // ---------- Business Tax Account - VPD card ----------
  val btaVpdCardTitle: By      = By.id("vpd-card-title")
  val btaVpdCardSubheading: By = By.id("vpd-card-subheading")
  val btaVpdCard: By           =
    By.xpath("//h2[@id='vpd-card-title']/ancestor::div[contains(@class,'card-full-container')][1]")
  val btaVpdReturnsSection: By = By.id("vpd-returns")
  val btaVpdReturnsLinks: By   = By.cssSelector("#vpd-returns a.govuk-link")

  def btaVpdReturnsLinkByText(text: String): By =
    By.xpath(s"//div[@id='vpd-returns']//a[contains(@class,'govuk-link') and normalize-space()='$text']")

}
