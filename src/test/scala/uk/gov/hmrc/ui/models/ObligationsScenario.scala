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

package uk.gov.hmrc.ui.models

import java.time.LocalDate

/** An obligations stub scenario (vaping-duty-stubs `/test-only/obligations/:vpdId/scenario/:name`) and the returns it
  * should produce for the trader today.
  */
final case class ObligationsScenario(
  name: String,
  due: Int = 0,
  overdue: Int = 0,
  dueDate: Option[LocalDate] = None,
  hasCompleted: Boolean = false,
  error: Boolean = false
) {
  def outstanding: Int = due + overdue

  /** BTA 7.1299.0+ cannot build the VPD card for 1 due + 1 or more overdue (the summary API omits currentReturn). */
  def isKnownBtaIssue: Boolean = due == 1 && overdue > 0
}

object ObligationsScenario {

  /** Expected returns for every scenario, using the stub's date rules:
    *   - `single-due`, `only-open`, `mixed`: latest open month due on the 7th of this month, so "due" on the 1st-7th
    *     and "overdue" from the 8th
    *   - `single-due-with-completed`, `single-due-one-overdue`, `single-due-multiple-overdue`: latest open month due
    *     tomorrow; older open months are always overdue
    */
  def all(today: LocalDate = LocalDate.now()): Seq[ObligationsScenario] = {

    def latestDueOn7th(name: String, totalOpen: Int, hasCompleted: Boolean): ObligationsScenario = {
      val dueDate = today.withDayOfMonth(7)
      if (dueDate.isBefore(today)) ObligationsScenario(name, overdue = totalOpen, hasCompleted = hasCompleted)
      else ObligationsScenario(name, 1, totalOpen - 1, Some(dueDate), hasCompleted)
    }

    def dueTomorrow(name: String, overdue: Int): ObligationsScenario =
      ObligationsScenario(name, 1, overdue, Some(today.plusDays(1)), hasCompleted = true)

    Seq(
      latestDueOn7th("single-due", totalOpen = 1, hasCompleted = false),
      dueTomorrow("single-due-with-completed", overdue = 0),
      dueTomorrow("single-due-one-overdue", overdue = 1),
      dueTomorrow("single-due-multiple-overdue", overdue = 3),
      latestDueOn7th("only-open", totalOpen = 3, hasCompleted = false),
      latestDueOn7th("mixed", totalOpen = 3, hasCompleted = true),
      ObligationsScenario("only-completed", hasCompleted = true),
      ObligationsScenario("none"),
      ObligationsScenario("error", error = true)
    )
  }
}
