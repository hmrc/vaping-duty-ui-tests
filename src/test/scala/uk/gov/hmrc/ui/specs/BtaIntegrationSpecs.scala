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

import uk.gov.hmrc.ui.models.{AuthUser, Enrolment, ObligationsScenario}
import uk.gov.hmrc.ui.pages.bta.BtaPage
import uk.gov.hmrc.ui.pages.vapingduty.VapingDutyPage
import uk.gov.hmrc.ui.specs.tags.{BtaIntegration, BtaKnownIssue}

/** BTA -> VPD integration. The user signs in and lands on their business tax account. For each obligations stub
  * scenario we check the Vaping Products Duty card, then follow it into VPD. Runs on local or staging (opt-in with
  * `./run_tests.sh -t BI`); scenarios are set through the vaping-duty-frontend test-only route.
  */
class BtaIntegrationSpecs extends BaseSpec {

  Feature("BTA to VPD integration: Vaping Products Duty card for each obligations scenario") {

    ObligationsScenario.all().foreach { scenario =>
      val tags = if (scenario.isKnownBtaIssue) Seq(BtaIntegration, BtaKnownIssue) else Seq(BtaIntegration)

      Scenario(s"BTA VPD card and journey into VPD for obligations scenario '${scenario.name}'", tags*) {
        val enrolment = Enrolment.RandomVpdId
        val vpdId     = enrolment.identifierValue

        Given(s"An approved VPD user ($vpdId) signs in and is redirected to their business tax account")
        VapingDutyPage.signIntoAuth(AuthUser.organisation(Some(enrolment)), BtaPage.btaHomeUrl)
        BtaPage.waitForVpdCard()

        And(s"the user's obligations are set to the '${scenario.name}' stub scenario")
        VapingDutyPage.setObligationsScenario(vpdId, scenario.name)

        When("the user opens their business tax account")
        BtaPage.goToBtaHome()

        Then("the Vaping Products Duty card is shown for their approval ID")
        assert(BtaPage.vpdCardTitle == BtaPage.vpdCardTitleText, "Expected the Vaping Products Duty card on BTA")
        assert(BtaPage.vpdCardSubheading.contains(vpdId), s"Expected the VPD card to show approval ID $vpdId")

        And("the card's 'Your returns' section is displayed")
        assert(!BtaPage.isVpdCardUnavailable, s"BTA could not display the VPD card: ${BtaPage.returnsSectionText}")

        And("the 'Your returns' section matches the scenario")
        assert(
          BtaPage.returnsSectionShows(scenario),
          s"Expected [${BtaPage.expectedReturnsText(scenario)}] but the card showed [${BtaPage.returnsSectionText}]"
        )
        assert(
          BtaPage.returnsLinksMatch(scenario),
          s"Expected links ${BtaPage.expectedReturnsLinks(scenario)} but the card had ${BtaPage.returnsLinkTexts}"
        )

        When("the user follows the card's returns link into VPD")
        BtaPage.followReturnsLinkIntoVpd()

        Then("the user lands on the expected VPD page")
        assert(
          VapingDutyPage.urlConfirmation(BtaPage.expectedVpdLandingUrl(scenario)),
          s"Expected to be on ${BtaPage.expectedVpdLandingUrl(scenario)}"
        )

        And("the VPD page agrees with the BTA card")
        assert(
          BtaPage.vpdPageMatchesCard(scenario),
          s"Expected VPD to show ${scenario.due} due and ${scenario.overdue} overdue returns"
        )
      }
    }
  }
}
