/*
 * Copyright 2025 HM Revenue & Customs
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

package uk.gov.hmrc.ui.pages.vapingduty

import uk.gov.hmrc.ui.pages.base.BasePage
import org.openqa.selenium.{By, JavascriptExecutor}
import org.openqa.selenium.support.ui.ExpectedConditions
import uk.gov.hmrc.selenium.webdriver.Driver
import uk.gov.hmrc.ui.helper.{AuthLoginStubSessionClient, TestOnlyPasscodeClient}
import uk.gov.hmrc.ui.models.AuthUser
import uk.gov.hmrc.ui.pages.vapingduty.VapingDutyLocators.*
import uk.gov.hmrc.ui.utils.PageCapture

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import scala.util.Random

object VapingDutyPage extends BasePage {

  private var completedReturnMonth: Option[String] = None
  private var completedReturnHref: Option[String]  = None

  // ---------- Base URLs ----------
  val vapingDutyBase: String                = redirectUrl.stripSuffix("/")
  private val authStubBase: String          = authLoginStubBaseUrl.stripSuffix("/")
  private val emailVerificationBase: String = emailVerificationUrl.stripSuffix("/")
  private val enrolmentFrontendBase: String = enrolmentUrl.stripSuffix("/")
  private val btaBase: String               = businessTaxAccountUrl.stripSuffix("/")
  private val payBase: String               = payUrl.stripSuffix("/")
  private val directDebitBase: String       = directDebitUrl.stripSuffix("/")

  // Auth-login-stub endpoints
  val ggSignInUrl: String = s"$authStubBase/gg-sign-in"
  val sessionUrl: String  = s"$authStubBase/session"

  // ---------- Test data ----------
  val emailAddressToVerify: String     = randomTestEmail()
  val emailAddressForWrongCode: String = randomTestEmail("IncorrectCode")
  val wrongConfirmationCode: String    = "DNCLRK"

  // ---------- Clients ----------
  private val passcodeClient    = new TestOnlyPasscodeClient()
  private val authSessionClient = new AuthLoginStubSessionClient()

  // ---------- Common route bases ----------
  private val enrolmentBase: String      = s"$vapingDutyBase/enrolment"
  private val contactPrefBase: String    = s"$vapingDutyBase/contact-preferences"
  private val completeReturnBase: String = s"$vapingDutyBase/complete-return"
  private val dutySuspendedBase: String  = s"$completeReturnBase/duty-suspended"
  private val declareDutyBase: String    = s"$completeReturnBase/declare-duty"
  private val adjustmentBase: String     = s"$completeReturnBase/adjustment"
  private val yourDetailsBase: String    = s"$completeReturnBase/your-details"

  // ---------- Enrolment URLs ----------
  val doYouHaveApprovalIdUrl: String   = s"$enrolmentBase/do-you-have-an-approval-id"
  val youNeedAnApprovalIdUrl: String   = s"$enrolmentBase/you-need-an-approval-id"
  val alreadyEnrolledUrl: String       = s"$enrolmentBase/already-enrolled"
  val administratorRequiredUrl: String = s"$enrolmentBase/organisation-administrator-required"

  val enrolmentAccessUrl: String =
    s"$enrolmentFrontendBase/HMRC-VPD-ORG/request-access-tax-scheme?useServiceNavigation&continue=$btaBase?useServiceNavigation"

  val businessAccountRoute: String = "business-account"

  // ---------- Test-only (stub) URLs ----------
  def obligationsScenarioUrl(vpdId: String, scenario: String): String =
    s"$vapingDutyBase/test-only/obligations/$vpdId/scenario/$scenario"

  def financialDataScenarioUrl(vpdId: String, scenario: String): String =
    s"$vapingDutyBase/test-only/financial-data/$vpdId/scenario/$scenario"

  // ---------- Contact preference URLs ----------
  val howShouldWeContactedYouUrl: String = s"$contactPrefBase/how-should-we-contact-you"
  val checkYourPostalAddressUrl: String  = s"$contactPrefBase/check-your-postal-address"
  val changeYourPostalAddressUrl: String = s"$contactPrefBase/change-your-postal-address"
  val enterEmailAddressUrl: String       = s"$contactPrefBase/enter-email-address"

  val emailContactPreferenceConfirmationUrl: String = s"$contactPrefBase/contact-preference-updated"
  val enterToConfirmCodeUrl: String                 = s"$contactPrefBase/confirm-email-address&origin=Vaping+Products+Duty"
  val confirmEmailAddressUrl: String                = s"$contactPrefBase/confirm-email-address"
  val tooManyAttemptsUrl: String                    = s"$contactPrefBase/too-many-attempts"

  // ---------- Complete return URLs ----------
  val beforeYouStartPageUrl: String             = s"$completeReturnBase/before-you-start"
  val taskListUrl: String                       = s"$completeReturnBase/task-list"
  val declareDutyUrl: String                    = s"$completeReturnBase/declare-duty"
  val amountOfVapingProductsReleasedUrl: String = s"$declareDutyBase/enter-amount-released"
  val checkYourAnswersUrl: String               = s"$completeReturnBase/check-your-answers"
  val returnSubmittedUrl: String                = s"$completeReturnBase/return-submitted"
  val viewYourReturnsUrl: String                = s"$vapingDutyBase/view-your-returns"
  val declareDutyCYAUrl: String                 = s"$declareDutyBase/duty-check-your-answers-summary"
  val returnDeclarationUrl: String              = s"$completeReturnBase/return-declaration"

  // ---------- Your Details URLs ----------
  val yourDetailsFullNameUrl: String       = s"$yourDetailsBase/what-is-your-full-name"
  val yourDetailsRoleUrl: String           = s"$yourDetailsBase/what-is-your-role-in-the-company"
  val yourDetailsEmailUrl: String          = s"$yourDetailsBase/what-is-your-business-email-address"
  val yourDetailsMiniCYAUrl: String        = s"$yourDetailsBase/check-your-answers"
  val changeYourDetailsFullNameUrl: String = s"$yourDetailsBase/change-what-is-your-full-name"
  val changeYourDetailsRoleUrl: String     = s"$yourDetailsBase/change-what-is-your-role-in-the-company"
  val changeYourDetailsEmailUrl: String    = s"$yourDetailsBase/change-what-is-your-business-email-address"
  val changeYourDetailsMiniCYAUrl: String  = s"$yourDetailsBase/change-check-your-answers"

  // ---------- Duty Suspended URLs ----------
  val dutySuspendedUrl: String         = s"$dutySuspendedBase/suspended-products"
  val receivedOrMovedAmountUrl: String = s"$dutySuspendedBase/enter-received-or-moved-amount"
  val dutySuspendedCYAUrl: String      = s"$dutySuspendedBase/duty-suspense-check-your-answers-summary"

  // ---------- Spoilt adjustment URLs ----------
  val declareSpoiltProductsUrl: String      = s"$adjustmentBase/declare-spoilt-products"
  val selectSpoiltPeriodUrl: String         = s"$adjustmentBase/select-spoilt-period"
  val enterSpoiltAmountUrl: String          = s"$adjustmentBase/enter-spoilt-amount"
  val addAnotherSpoiltAdjustmentUrl: String = s"$adjustmentBase/add-another-spoilt-adjustment"
  val spoiltProductsCYAUrl: String          = s"$adjustmentBase/check-your-spoilt-products-answers"
  val removeSpoiltAdjustmentUrl: String     = s"$adjustmentBase/remove-spoilt-adjustment"

  // ---------- Over / Under adjustment URLs ----------
  val declareAdjustmentsUrl: String                = s"$adjustmentBase/declare-adjustments"
  val selectAdjustmentPeriodUrl: String            = s"$adjustmentBase/select-period"
  val enterOverOrUnderDeclarationAmountUrl: String = s"$adjustmentBase/enter-over-or-under-declaration-amount"
  val adjustmentCYAUrl: String                     = s"$adjustmentBase/check-your-answers"
  val adjustmentReasonUrl: String                  = s"$adjustmentBase/reason-for-adjustment"
  val removeAdjustmentUrl: String                  = s"$adjustmentBase/remove-adjustment"

  // ---------- View Payments URL ----------
  val viewPaymentsUrl: String = s"$vapingDutyBase/view-payments"
  val startPaymentUrl: String = s"$payBase/select-payment-amount"

  // ---------- Main check your answers ----------
  val changeDeclareDutyCYAUrl: String    = s"$declareDutyBase/change-duty-check-your-answers-summary"
  val changeSpoiltProductsCYAUrl: String = s"$adjustmentBase/change-check-your-spoilt-products-answers"
  val changeAdjustmentCYAUrl: String     = s"$adjustmentBase/change-check-your-answers"
  val changeDutySuspendedCYAUrl: String  = s"$dutySuspendedBase/change-duty-suspense-check-your-answers-summary"

  // ---------- Direct Debit redirect url ----------
  val directDebitAccessUrl: String = s"$directDebitBase/enter-email-address"

  // ---------- Service unavailable URLs ----------
  val insolvencyServiceUnavailableUrl: String = s"$vapingDutyBase/service-unavailable-insolvency"

  def authStubSession(): uk.gov.hmrc.ui.helper.AuthStubSession =
    authSessionClient.getSession(Driver.instance)

  def latestEmailPasscode(email: String): String = {
    val authStub = authStubSession()
    passcodeClient.getLatestPasscode(
      baseUrl = emailVerificationBase,
      email = email,
      authorization = authStub.bearerToken,
      sessionId = authStub.sessionId
    )
  }

  def randomTestEmail(email: String = "autotest"): String = {
    val formatter = DateTimeFormatter.ofPattern("ddMMmmss")
    val timestamp = LocalDateTime.now().format(formatter)
    s"$email$timestamp@example.com"
  }

  def randomConsonantCode(): String = {
    val consonants = "DNCLRK"
    (1 to 5)
      .map(_ => consonants(Random.nextInt(consonants.length)))
      .mkString
  }

  def goToUrl(url: String): Unit = {
    get(url)
    fluentWait.until(ExpectedConditions.urlContains(url))
  }

  def signIntoAuth(user: AuthUser, redirectUrl: String = doYouHaveApprovalIdUrl): Unit = {
    Driver.instance.manage().deleteAllCookies()
    get(ggSignInUrl)
    sendKeys(redirectionUrlField, redirectUrl)
    selectByValue(affinityGroupSelect, user.affinityGroup)

    user.enrolment.foreach { e =>
      sendKeys(enrolmentKey, e.enrolmentKey)
      sendKeys(identifierName, e.identifierName)
      sendKeys(identifierValue, e.identifierValue)
      sendKeys(credIdField, e.credId.getOrElse(""))
    }

    click(submitButton)
  }

  def urlConfirmation(expectedUrl: String): Boolean = {
    val confirmed =
      try
        fluentWait.until { driver =>
          driver.getCurrentUrl.contains(expectedUrl)
        }
      catch {
        case e: org.openqa.selenium.TimeoutException =>
          throw new AssertionError(
            s"Page did not load within 15s.\n  Expected URL containing: $expectedUrl\n  Actual URL: ${Driver.instance.getCurrentUrl}",
            e
          )
      }
    PageCapture.fromCurrentUrl()
    confirmed
  }

  def selectVapingDutyProductsIdRadio(hasVapingProductsId: Boolean): Unit = {
    click(if (hasVapingProductsId) yesRadioButton else noRadioButton)
    click(continueButton)
  }

  def selectDeclareVapingProductsForDutyRadio(declareVapingProductsForDuty: Boolean): Unit = {
    click(if (declareVapingProductsForDuty) yesRadioButton else noRadioButton)
    click(saveAndContinueButton)
  }

  def selectHaveYouReceivedDutySuspenseRadio(declareVapingProductsDutySuspense: Boolean): Unit = {
    click(if (declareVapingProductsDutySuspense) yesRadioButton else noRadioButton)
    click(saveAndContinueButton)
  }

  def clickContinueToBusinessTaxAccount(): Unit =
    click(continueToBTAButton)

  def clickContinueOnBeforeYouStartPage(): Unit =
    click(continueBeforeYouStart)

  def clickSubmitReturnLink(): Unit =
    click(submitReturnLink)

  def clickSaveAndContinue(): Unit = {
    waitForElementToBeVisible(saveAndContinueButton)
    click(saveAndContinueButton)
  }

  def clickViewReturnLink(): Unit =
    click(viewReturnLink)

  def clickPayNowByDirectDebitLink(): Unit =
    click(payNowByDirectDebitLink)

  def clickLinkFromTaskList(task: String): Unit =
    task match {
      case "declareDuty" =>
        click(declareDutyLink)

      case "checkYourAnswers" =>
        click(checkYourAnswersLink)

      case "spoiltAdjustments" =>
        click(spoiltAdjustmentsLink)

      case "overUnderAdjustments" =>
        click(overUnderAdjustmentsLink)

      case "dutySuspended" =>
        click(dutySuspendedLink)

      case _ =>
        throw new IllegalArgumentException(s"Unknown task link: $task")
    }

  def selectContactPreference(contactPreference: String): Unit = {
    click(if (contactPreference == "Post") postContactPreferenceRadioButton else emailContactPreferenceRadioButton)
    click(continueContactPreference)
  }

  def clickConfirmAddress(): Unit =
    click(confirmAddressButton)

  def clickConfirmAndSubmit(): Unit =
    click(confirmAndSubmitButton)

  def clickDeclarationConfirmAndSubmit(): Unit = {
    waitForElementToBeVisible(declarationConfirmAndSubmitButton)
    click(declarationConfirmAndSubmitButton)
  }

  def submitEmailAddress(emailAddress: String): Unit = {
    waitForElementToBeVisible(emailContactField)
    sendKeys(emailContactField, emailAddress)
    waitForElementToBeVisible(continueContactPreference)
    click(continueContactPreference)
  }

  def submitConfirmationCode(email: String): Unit = {
    val code = latestEmailPasscode(email)
    waitForElementToBeVisible(emailConfirmationCodeField)
    sendKeys(emailConfirmationCodeField, code)
    waitForElementToBeVisible(emailConfirmationCodeConfirmButton)
    click(emailConfirmationCodeConfirmButton)
  }

  private def timeOrigin(): Double =
    Driver.instance
      .asInstanceOf[JavascriptExecutor]
      .executeScript("return performance.timeOrigin;")
      .asInstanceOf[Number]
      .doubleValue()

  private def waitForReload(previousTimeOrigin: Double): Unit = {
    fluentWait.until(_ => timeOrigin() != previousTimeOrigin)

    fluentWait.until { _ =>
      Driver.instance
        .asInstanceOf[JavascriptExecutor]
        .executeScript("return document.readyState;")
        .toString == "complete"
    }
  }

  def submitIncorrectConfirmationCodeSixTimes(wrongCode: String): Unit =
    (1 to 6).foreach { _ =>
      fluentWait.until(ExpectedConditions.elementToBeClickable(emailConfirmationCodeField))
      val before = timeOrigin()
      sendKeys(emailConfirmationCodeField, wrongCode)
      click(emailConfirmationCodeConfirmButton)
      waitForReload(before)
    }

  def confirmCodeHasBeenReceivedAndApproved(): Unit = {
    waitForElementToBeVisible(saveAndContinueButton)
    click(saveAndContinueButton)
  }

  def submitTotalMillilitresOfVapingLiquid(amount: String): Unit = {
    waitForElementToBeVisible(vapingLiquidField)
    sendKeys(vapingLiquidField, amount)
    click(saveAndContinueButton)
  }

  def submitDutySuspenseMovedOrReceived(amount: String): Unit = {
    waitForElementToBeVisible(vapingLiquidReceivedField)
    sendKeys(vapingLiquidReceivedField, amount)
    waitForElementToBeVisible(vapingLiquidMovedField)
    sendKeys(vapingLiquidMovedField, amount)
    click(saveAndContinueButton)
  }

  def addAdjustmentReason(reason: String): Unit = {
    waitForElementToBeVisible(adjustmentReasonField)
    sendKeys(adjustmentReasonField, reason)
    click(saveAndContinueButton)
  }

  def selectHasSpoiltProductsRadio(hasSpoiltProducts: Boolean): Unit = {
    click(if (hasSpoiltProducts) yesRadioButton else noRadioButton)
    click(saveAndContinueButton)
  }

  def clickSelectSpoiltPeriod(): Unit =
    click(selectSpoiltPeriodLink)

  def submitSpoiltAmount(amount: String): Unit = {
    waitForElementToBeVisible(spoiltAmountField)
    sendKeys(spoiltAmountField, amount)
    click(saveAndContinueButton)
  }

  def selectAddAnotherSpoiltAdjustment(addAnother: Boolean): Unit = {
    click(if (addAnother) yesRadioButton else noRadioButton)
    click(saveAndContinueButton)
  }

  def submitYourDetailsField(field: By, value: String): Unit = {
    waitForElementToBeVisible(field)
    sendKeys(field, value)
    clickSaveAndContinue()
  }

  def SubmitYourFullName(fullName: String): Unit =
    submitYourDetailsField(yourDetailsFullNameField, fullName)

  def SubmitYourRole(companyRole: String): Unit =
    submitYourDetailsField(yourDetailsCompanyRoleField, companyRole)

  def SubmitYourEmail(emailAddress: String): Unit =
    submitYourDetailsField(yourDetailsEmailField, emailAddress)

  def clickChangeDutySuspended(): Unit =
    click(changeDutySuspendedLink)

  def clickChangeDeclareDuty(): Unit =
    click(changeDeclareDutyLink)

  // ---------- Over / Under adjustments ----------
  def selectHasOverUnderAdjustmentsRadio(hasAdjustments: Boolean): Unit = {
    click(if (hasAdjustments) yesRadioButton else noRadioButton)
    click(saveAndContinueButton)
  }

  def clickSelectAdjustmentPeriod(): Unit =
    click(firstAdjustmentPeriodLink)

  def submitOverOrUnderAdjustment(adjustmentType: String, amount: String): Unit = {
    adjustmentType match {
      case "underDeclared" =>
        click(underDeclaredAdjustmentRadio)
        waitForElementToBeVisible(underDeclaredVolumeField)
        sendKeys(underDeclaredVolumeField, amount)

      case "overDeclared" =>
        click(overDeclaredAdjustmentRadio)
        waitForElementToBeVisible(overDeclaredVolumeField)
        sendKeys(overDeclaredVolumeField, amount)

      case _ =>
        throw new IllegalArgumentException(
          s"Unknown adjustment type: $adjustmentType (expected 'underDeclared' or 'overDeclared')"
        )
    }
    click(saveAndContinueButton)
  }

  def selectAddAnotherAdjustment(addAnother: Boolean): Unit = {
    click(if (addAnother) yesRadioButton else noRadioButton)
    click(saveAndContinueButton)
  }

  def clickChangeAdjustmentVolume(): Unit =
    click(changeAdjustmentVolumeLink)

  def clickRemoveAdjustmentLink(): Unit =
    click(removeAdjustmentLink)

  def confirmRemoveAdjustment(remove: Boolean): Unit = {
    click(if (remove) yesRadioButton else noRadioButton)
    click(saveAndContinueButton)
  }

  def clickRemoveSpoiltAdjustmentLink(): Unit =
    click(removeSpoiltAdjustmentLink)

  def confirmRemoveSpoiltAdjustment(remove: Boolean): Unit = {
    click(if (remove) yesRadioButton else noRadioButton)
    click(saveAndContinueButton)
  }

  private def capturedReturnMonth: String =
    completedReturnMonth.getOrElse(
      throw new IllegalStateException("No outstanding return month was captured before clicking")
    )

  def completedReturnUrl: String =
    completedReturnHref.getOrElse(
      throw new IllegalStateException("No completed return URL was captured before clicking")
    )

  def clickFirstOutstandingReturnLink(): Unit = {
    val link = Driver.instance.findElement(VapingDutyLocators.firstOutstandingReturnLink)
    completedReturnMonth = Option(link.getText).map(_.trim.split("\\s+").head)
    click(VapingDutyLocators.firstOutstandingReturnLink)
  }

  def clickFirstCompletedReturnLink(): Unit =
    click(VapingDutyLocators.firstCompletedReturnLink)

  def clickCompletedReturnLinkForSelectedPeriod(): Unit = {
    val completedPeriod = VapingDutyLocators.completedReturnLinkByMonth(capturedReturnMonth)
    val link            = Driver.instance.findElement(completedPeriod)
    completedReturnHref = Option(link.getAttribute("href")).map(_.trim)
    click(completedPeriod)
  }

  def clickDeclareDutyChangeLink(): Unit = click(VapingDutyLocators.declareDutyChangeLink)

  def clickSpoiltProductsChangeLink(): Unit = click(VapingDutyLocators.spoiltProductsChangeLink)

  def clickOverOrUnderAdjustmentChangeLink(): Unit = click(VapingDutyLocators.overOrUnderAdjustmentChangeLink)

  def clickDutySuspendedChangeLink(): Unit = click(VapingDutyLocators.dutySuspendedChangeLink)

  // ---------- View Payments - Actions ----------
  def clickPayNowLink(): Unit = click(payNowLink)
  def clickBackButton(): Unit = click(backButton)

  // ---------- Test-only obligations stub - Actions ----------
  /** Sets the obligations stub scenario through the vaping-duty-frontend test-only route. Needs a signed-in session, so
    * call it after signing in. Available on local and staging.
    */
  def setObligationsScenario(vpdId: String, scenario: String): Unit = {
    goToUrl(obligationsScenarioUrl(vpdId, scenario))
    val body = Driver.instance.getPageSource
    if (!body.contains(s"Successfully set scenario '$scenario'")) {
      throw new IllegalStateException(s"Failed to set obligations scenario [$scenario] for [$vpdId]: $body")
    }
  }

  /** Sets the financial data stub scenario through the vaping-duty-frontend test-only route. Needs a signed-in session,
    * so call it after signing in. Available on local and staging.
    */
  def setFinancialDataScenario(vpdId: String, scenario: String): Unit = {
    goToUrl(financialDataScenarioUrl(vpdId, scenario))
    val body = Driver.instance.getPageSource
    if (!body.contains(s"Successfully set scenario '$scenario'")) {
      throw new IllegalStateException(s"Failed to set financial data scenario [$scenario] for [$vpdId]: $body")
    }
  }

  // ---------- View Your Returns - Queries ----------
  def waitForViewYourReturnsPage(): Unit = waitForElementToBeVisible(viewYourReturnsHeading)

  def mainContentText: String      = elementText(mainContent)
  def dueReturnsCount: Int         = Driver.instance.findElements(dueReturnTags).size
  def overdueReturnsCount: Int     = Driver.instance.findElements(overdueReturnTags).size
  def outstandingReturnsCount: Int = Driver.instance.findElements(firstOutstandingReturnLink).size

  def isServiceProblemPageShown: Boolean =
    mainContentText.contains("Sorry, there is a problem with the service")

  /** True when the VPD returns page shows exactly this many Due and Overdue returns. */
  def viewYourReturnsShows(due: Int, overdue: Int): Boolean = {
    waitForViewYourReturnsPage()
    dueReturnsCount == due && overdueReturnsCount == overdue
  }

}
