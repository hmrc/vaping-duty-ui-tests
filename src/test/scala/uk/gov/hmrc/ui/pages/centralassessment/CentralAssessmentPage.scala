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
import uk.gov.hmrc.selenium.webdriver.Driver
import uk.gov.hmrc.ui.pages.base.BasePage
import uk.gov.hmrc.ui.pages.centralassessment.CentralAssessmentLocators.*
import uk.gov.hmrc.ui.pages.vapingduty.VapingDutyPage

/** Central assessment (CA) pages: the CA row on View payments, Manage central assessment and Pay central assessment
  * charge. Data comes from the vaping-duty-stubs financial-data scenario `central-assessment`.
  */
object CentralAssessmentPage extends BasePage {

  private val vapingDutyBase: String = VapingDutyPage.vapingDutyBase

  // ---------- Stub data (vaping-duty-stubs FinancialDataStubData) ----------
  val centralAssessmentScenario: String        = "central-assessment"
  val centralAssessmentChargeReference: String = "XCVPD0000000001"
  val centralAssessmentAmount: String          = "£3,000"
  val centralAssessmentDescription: String     = "Central assessment charge"

  // ---------- URLs ----------
  val manageCentralAssessmentUrl: String = s"$vapingDutyBase/manage-central-assessment"
  val payCentralAssessmentUrl: String    = s"$vapingDutyBase/pay-central-assessment"

  // ---------- Actions ----------
  def clickManageLink(chargeReference: String = centralAssessmentChargeReference): Unit =
    click(manageLinkByChargeReference(chargeReference))

  def selectSubmitReturn(): Unit = {
    waitForElementToBeVisible(submitReturnRadio)
    click(submitReturnRadio)
    click(continueButton)
  }

  def selectPayCharge(): Unit = {
    waitForElementToBeVisible(payChargeRadio)
    click(payChargeRadio)
    click(continueButton)
  }

  def clickPayNow(): Unit = {
    waitForElementToBeVisible(payNowButton)
    click(payNowButton)
  }

  // ---------- Queries ----------
  def outstandingRowText(chargeReference: String): String = {
    waitForElementToBeVisible(outstandingPaymentsTable)
    elementText(outstandingRowByChargeReference(chargeReference))
  }

  def hasManageLink(chargeReference: String): Boolean = isPresent(manageLinkByChargeReference(chargeReference))

  def hasPayNowLink(chargeReference: String): Boolean = isPresent(payNowLinkByChargeReference(chargeReference))

  def payFrontendPrepopulatedAmount: String = {
    waitForElementToBeVisible(prepopulatedAmountLabel)
    elementText(prepopulatedAmountLabel)
  }

  private def isPresent(locator: By): Boolean = !Driver.instance.findElements(locator).isEmpty

}
