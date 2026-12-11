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

import uk.gov.hmrc.ui.pages.base.BasePage
import uk.gov.hmrc.ui.pages.vapingduty.VapingDutyPage
import org.openqa.selenium.support.ui.ExpectedConditions
import uk.gov.hmrc.selenium.webdriver.Driver
import uk.gov.hmrc.ui.models.ObligationsScenario
import uk.gov.hmrc.ui.pages.bta.BtaLocators.*
import uk.gov.hmrc.ui.pages.vapingduty.VapingDutyLocators.businessTaxAccountUrl
import uk.gov.hmrc.ui.utils.PageCapture

import scala.jdk.CollectionConverters.*

/** Business Tax Account home page and its Vaping Products Duty card. */
object BtaPage extends BasePage {

  private val btaBase: String = businessTaxAccountUrl.stripSuffix("/")

  // ---------- URLs ----------
  val btaHomeUrl: String = s"$btaBase?useServiceNavigation"

  // ---------- Card content (business-tax-account VpdReturnsViewModel) ----------
  val vpdCardTitleText: String       = "Vaping Products Duty"
  val vpdCardUnavailableText: String =
    "We are temporarily unable to display your Vaping Products Duty details. Try again later."

  private val completeReturnLinkText  = "Complete your return"
  private val viewPastReturnsLinkText = "View past returns"
  private val manageReturnsLinkText   = "Manage your returns"

  // ---------- Actions ----------
  def goToBtaHome(): Unit = {
    get(btaHomeUrl)
    waitForVpdCard()
  }

  def waitForVpdCard(): Unit = {
    fluentWait.until(ExpectedConditions.urlContains(btaBase))
    waitForElementToBeVisible(btaVpdCardTitle)
    PageCapture.fromCurrentUrl()
  }

  /** Follows the first link in the card's "Your returns" section into VPD. If the card has no returns link (no returns,
    * or a returns error), goes to the VPD returns page directly.
    */
  def followReturnsLinkIntoVpd(): Unit =
    returnsLinkTexts.headOption match {
      case Some(linkText) => click(btaVpdReturnsLinkByText(linkText))
      case None           => VapingDutyPage.goToUrl(VapingDutyPage.viewYourReturnsUrl)
    }

  // ---------- Queries ----------
  def vpdCardTitle: String      = elementText(btaVpdCardTitle)
  def vpdCardSubheading: String = elementText(btaVpdCardSubheading)

  def isVpdCardUnavailable: Boolean = elementText(btaVpdCard).contains(vpdCardUnavailableText)

  /** Text of the card's "Your returns" section, or of the whole card if BTA could not build it. */
  def returnsSectionText: String =
    if (Driver.instance.findElements(btaVpdReturnsSection).isEmpty) elementText(btaVpdCard)
    else elementText(btaVpdReturnsSection)

  def returnsLinkTexts: Seq[String] =
    Driver.instance.findElements(btaVpdReturnsLinks).asScala.toSeq.map(e => normaliseText(e.getText))

  def returnsSectionShows(scenario: ObligationsScenario): Boolean =
    returnsSectionText.startsWith("Your returns") && returnsSectionText.contains(expectedReturnsText(scenario))

  def returnsLinksMatch(scenario: ObligationsScenario): Boolean =
    returnsLinkTexts == expectedReturnsLinks(scenario)

  /** After following the card into VPD, checks the VPD page agrees with what the card showed. */
  def vpdPageMatchesCard(scenario: ObligationsScenario): Boolean =
    if (scenario.error) VapingDutyPage.isServiceProblemPageShown
    else if (scenario.outstanding == 1) true // before you start page; the URL check covers it
    else VapingDutyPage.viewYourReturnsShows(scenario.due, scenario.overdue)

  // ---------- Expected values ----------
  /** Expected "Your returns" text. With 1 due return and late returns, BTA shows no due date (DL-21465), because the
    * summary API only sends `currentReturn` when exactly one return is outstanding.
    */
  def expectedReturnsText(scenario: ObligationsScenario): String = {
    def newReturn = scenario.dueDate
      .map(d =>
        s"A new return is ready to complete. It must be done on or before the ${ordinal(d.getDayOfMonth)} of this month."
      )
      .getOrElse(throw new IllegalStateException(s"Scenario ${scenario.name} has a due return but no due date"))

    (scenario.error, scenario.due, scenario.overdue) match {
      case (true, _, _) => "We cannot display your Vaping Products Duty return details."
      case (_, 1, 0)    => newReturn
      case (_, 1, n)    => s"$newReturnReady You also have ${lateReturns(n)}"
      case (_, 0, 0)    => "You have no returns to complete."
      case (_, 0, n)    => s"You have ${lateReturns(n)}"
      case _            => throw new IllegalStateException(s"Unexpected returns state for scenario $scenario")
    }
  }

  private val newReturnReady = "A new return is ready to complete."

  def expectedReturnsLinks(scenario: ObligationsScenario): Seq[String] = {
    val pastReturns = if (scenario.hasCompleted) Seq(viewPastReturnsLinkText) else Nil
    if (scenario.error) Nil
    else
      scenario.outstanding match {
        case 0 => pastReturns
        case 1 => completeReturnLinkText +: pastReturns
        case _ => Seq(manageReturnsLinkText)
      }
  }

  /** VPD page the card's returns link should take the user to. */
  def expectedVpdLandingUrl(scenario: ObligationsScenario): String =
    if (!scenario.error && scenario.outstanding == 1) VapingDutyPage.beforeYouStartPageUrl
    else VapingDutyPage.viewYourReturnsUrl

  private def lateReturns(n: Int): String = if (n == 1) "1 late return." else s"$n late returns."

  private def ordinal(day: Int): String = {
    val suffix =
      if ((11 to 13).contains(day % 100)) "th"
      else
        day % 10 match {
          case 1 => "st"
          case 2 => "nd"
          case 3 => "rd"
          case _ => "th"
        }
    s"$day$suffix"
  }
}
