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

import uk.gov.hmrc.ui.models.{AuthUser, Enrolment}
import uk.gov.hmrc.ui.pages.centralassessment.CentralAssessmentPage
import uk.gov.hmrc.ui.pages.vapingduty.VapingDutyPage
import uk.gov.hmrc.ui.specs.tags.{CentralAssessment, VapingDutyTest, ZapAccessibility}

class CentralAssessmentSpecs extends BaseSpec {

  Feature("Vaping Duty Central Assessment Tests") {

    Scenario(
      "Vaping Duty Journey User views a central assessment on view payments",
      CentralAssessment,
      VapingDutyTest,
      ZapAccessibility
    ) {
      val enrolment = Enrolment.RandomVpdId
      val vpdId     = enrolment.identifierValue

      Given("An approved vaping product manufacturer has been issued with a central assessment")
      VapingDutyPage.signIntoAuth(
        AuthUser.organisation(Some(enrolment)),
        VapingDutyPage.viewPaymentsUrl
      )
      VapingDutyPage.setFinancialDataScenario(vpdId, CentralAssessmentPage.centralAssessmentScenario)

      When("User opens the view payments page")
      VapingDutyPage.goToUrl(VapingDutyPage.viewPaymentsUrl)

      Then("User should be on the vaping products duty payments page")
      assert(
        VapingDutyPage.urlConfirmation(VapingDutyPage.viewPaymentsUrl),
        "Expected to be on the vaping products duty payments page"
      )

      And("The central assessment charge is shown with the amount owed")
      val caRow = CentralAssessmentPage.outstandingRowText(CentralAssessmentPage.centralAssessmentChargeReference)
      assert(
        caRow.contains(CentralAssessmentPage.centralAssessmentDescription),
        s"Expected the row to say [${CentralAssessmentPage.centralAssessmentDescription}] but got [$caRow]"
      )
      assert(
        caRow.contains(s"${CentralAssessmentPage.centralAssessmentAmount}.00"),
        s"Expected the row to show [${CentralAssessmentPage.centralAssessmentAmount}.00] but got [$caRow]"
      )

      And("The central assessment charge has a Manage link instead of a Pay now link")
      assert(
        CentralAssessmentPage.hasManageLink(CentralAssessmentPage.centralAssessmentChargeReference),
        "Expected a Manage link for the central assessment charge"
      )
      assert(
        !CentralAssessmentPage.hasPayNowLink(CentralAssessmentPage.centralAssessmentChargeReference),
        "Expected no Pay now link for the central assessment charge"
      )
    }

    Scenario(
      "Vaping Duty Journey User pays a central assessment charge",
      CentralAssessment,
      VapingDutyTest,
      ZapAccessibility
    ) {
      val enrolment = Enrolment.RandomVpdId
      val vpdId     = enrolment.identifierValue

      Given("An approved vaping product manufacturer has been issued with a central assessment")
      VapingDutyPage.signIntoAuth(
        AuthUser.organisation(Some(enrolment)),
        VapingDutyPage.viewPaymentsUrl
      )
      VapingDutyPage.setFinancialDataScenario(vpdId, CentralAssessmentPage.centralAssessmentScenario)
      VapingDutyPage.goToUrl(VapingDutyPage.viewPaymentsUrl)

      When("User clicks the Manage link for the central assessment charge")
      CentralAssessmentPage.clickManageLink()

      Then("User should be on the manage central assessment page")
      assert(
        VapingDutyPage.urlConfirmation(CentralAssessmentPage.manageCentralAssessmentUrl),
        "Expected to be on the manage central assessment page"
      )

      When("User selects Pay central assessment charge and continues")
      CentralAssessmentPage.selectPayCharge()

      Then("User should be on the pay central assessment charge page")
      assert(
        VapingDutyPage.urlConfirmation(CentralAssessmentPage.payCentralAssessmentUrl),
        "Expected to be on the pay central assessment charge page"
      )

      When("User clicks Pay now")
      CentralAssessmentPage.clickPayNow()

      Then("User should be on the payment start page")
      assert(
        VapingDutyPage.urlConfirmation(VapingDutyPage.startPaymentUrl),
        "Expected to be on the payment selection page"
      )

      And("The amount to pay is the central assessment charge")
      assert(
        CentralAssessmentPage.payFrontendPrepopulatedAmount.contains(CentralAssessmentPage.centralAssessmentAmount),
        s"Expected to be offered ${CentralAssessmentPage.centralAssessmentAmount}"
      )

      When("User clicks the back button")
      VapingDutyPage.clickBackButton()

      Then("User should be back on the pay central assessment charge page")
      assert(
        VapingDutyPage.urlConfirmation(CentralAssessmentPage.payCentralAssessmentUrl),
        "Expected to be back on the pay central assessment charge page"
      )
    }

    Scenario(
      "Vaping Duty Journey User submits their missed return from a central assessment",
      CentralAssessment,
      VapingDutyTest,
      ZapAccessibility
    ) {
      val enrolment = Enrolment.RandomVpdId
      val vpdId     = enrolment.identifierValue

      Given("An approved vaping product manufacturer has been issued with a central assessment for a missed return")
      VapingDutyPage.signIntoAuth(
        AuthUser.organisation(Some(enrolment)),
        VapingDutyPage.viewPaymentsUrl
      )
      VapingDutyPage.setObligationsScenario(vpdId, "single-due")
      VapingDutyPage.setFinancialDataScenario(vpdId, CentralAssessmentPage.centralAssessmentScenario)
      VapingDutyPage.goToUrl(VapingDutyPage.viewPaymentsUrl)

      When("User clicks the Manage link for the central assessment charge")
      CentralAssessmentPage.clickManageLink()

      Then("User should be on the manage central assessment page")
      assert(
        VapingDutyPage.urlConfirmation(CentralAssessmentPage.manageCentralAssessmentUrl),
        "Expected to be on the manage central assessment page"
      )

      When("User selects Submit my return and continues")
      CentralAssessmentPage.selectSubmitReturn()

      Then("User should be on before you start page")
      assert(
        VapingDutyPage.urlConfirmation(VapingDutyPage.beforeYouStartPageUrl),
        "Expected to be on the before you start page"
      )

      When("User Clicks on continue on before you start page")
      VapingDutyPage.clickContinueOnBeforeYouStartPage()

      Then("User should be on task list page")
      assert(
        VapingDutyPage.urlConfirmation(VapingDutyPage.taskListUrl),
        "Expected to be on the task list page"
      )
    }
  }
}
