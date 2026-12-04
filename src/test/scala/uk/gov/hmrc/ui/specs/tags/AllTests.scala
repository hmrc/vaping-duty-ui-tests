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

package uk.gov.hmrc.ui.specs.tags

import org.scalatest.Tag

object VapingDutyTest extends Tag("VapingDutyTest")

object EnrolmentClaim extends Tag("EnrolmentClaim")

object ContactPreference extends Tag("ContactPreference")

object CompleteReturn extends Tag("CompleteReturn")

object ViewPayments extends Tag("ViewPayments")

object ZapAccessibility extends Tag("ZapAccessibility")

object BtaIntegration extends Tag("BtaIntegration")

/** BTA integration scenarios that currently fail because of a known defect (VPD tile errors when a trader has 1 due
  * return and 1 or more overdue returns). Exclude with `-l BtaKnownIssue`.
  */
object BtaKnownIssue extends Tag("BtaKnownIssue")
