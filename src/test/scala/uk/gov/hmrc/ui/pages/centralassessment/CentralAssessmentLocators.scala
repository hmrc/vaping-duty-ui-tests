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

package uk.gov.hmrc.ui.pages.centralassessment

import org.openqa.selenium.By

object CentralAssessmentLocators {

  // ---------- View Payments ----------
  // The table has no id of its own, so it is found from the section heading above it
  private val outstandingTableXpath = "//h2[@id='outstanding-payments-heading']/following::table[1]"

  val outstandingPaymentsTable: By = By.xpath(outstandingTableXpath)

  def outstandingRowByChargeReference(chargeReference: String): By =
    By.xpath(s"$outstandingTableXpath//tr[contains(normalize-space(),'$chargeReference')]")

  def manageLinkByChargeReference(chargeReference: String): By =
    By.cssSelector(s"a[href*='/manage-central-assessment/$chargeReference']")

  def payNowLinkByChargeReference(chargeReference: String): By =
    By.cssSelector(s"a[href*='/start-payment/$chargeReference']")

  // ---------- Manage central assessment ----------
  // GOV.UK radio inputs are visually hidden, so the labels are clicked
  val submitReturnRadio: By = By.cssSelector("label[for='value_0']")
  val payChargeRadio: By    = By.cssSelector("label[for='value_1']")
  val continueButton: By    = By.cssSelector("#main-content form button.govuk-button")

  // ---------- Pay central assessment charge ----------
  val payNowButton: By = By.cssSelector("a.govuk-button[href*='/start-central-assessment-payment/']")

  // ---------- Pay frontend: select payment amount ----------
  val prepopulatedAmountLabel: By = By.cssSelector("label[for='usePrepopulatedAmount']")

}
