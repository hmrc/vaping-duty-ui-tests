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

package uk.gov.hmrc.ui.utils

import org.openqa.selenium.By
import org.scalactic.source
import org.scalatest.exceptions.TestFailedException
import org.scalatest.{Failed, Outcome}
import uk.gov.hmrc.selenium.webdriver.Driver

import scala.collection.mutable.ListBuffer
import scala.jdk.CollectionConverters._
import scala.util.Try

/** Records the Given/When/Then steps of a scenario. When the scenario fails it prints a block to the console (the
  * Jenkins log) naming the step that failed, its spec file line, the reason, and the page the browser was on. The same
  * details go into the failure message, so they also show in the HTML test report.
  */
final class StepLogger(specName: String) {

  private case class Step(keyword: String, text: String, pos: source.Position) {
    def location: String = s"${pos.fileName}:${pos.lineNumber}"
    def describe: String = s"$keyword $text"
  }

  private val steps        = ListBuffer.empty[Step]
  private var scenario     = ""
  private val stepsToPrint = 8

  def startScenario(name: String): Unit = {
    steps.clear()
    scenario = name
  }

  def step(keyword: String, text: String, pos: source.Position): Unit =
    steps += Step(keyword, text, pos)

  def finishScenario(outcome: Outcome): Outcome = outcome match {
    case Failed(cause) =>
      val failedStep = steps.lastOption
      val page       = pageState()
      val reason     = reasonFor(cause)

      println(report(failedStep, reason, page))
      Failed(withStepDetails(cause, failedStep, reason, page))
    case other         => other
  }

  private def report(failedStep: Option[Step], reason: String, page: Seq[String]): String = {
    val line    = "=" * 100
    val history = steps.toList.takeRight(stepsToPrint).zipWithIndex.map { case (s, i) =>
      val marker = if (i == steps.size.min(stepsToPrint) - 1) ">> FAILED" else "   passed"
      f"  $marker  ${s.describe}%-80s (${s.location})"
    }
    val skipped = steps.size - stepsToPrint

    (Seq(
      "",
      line,
      s"UI TEST FAILURE: $specName",
      s"Scenario    : $scenario",
      s"Failed step : ${failedStep.fold("(failed before the first step)")(_.describe)}",
      s"Spec line   : ${failedStep.fold("-")(_.location)}",
      s"Reason      : $reason"
    ) ++ page.map("  " + _) ++
      Seq("", s"Steps (last $stepsToPrint):") ++
      (if (skipped > 0) Seq(s"  ... $skipped earlier steps passed") else Nil) ++
      history ++
      Seq(line, "")).mkString("\n")
  }

  // Put the step and page into the failure message. Assertion failures keep their own line
  // number; other exceptions (Selenium timeouts, stub errors) are reported at the failed step's line.
  private def withStepDetails(
    cause: Throwable,
    failedStep: Option[Step],
    reason: String,
    page: Seq[String]
  ): Throwable = {
    val details =
      (Seq(s"Failed at step: ${failedStep.fold("(before first step)")(s => s"${s.describe} (${s.location})")}") ++ page)
        .mkString("\n")

    cause match {
      case tfe: TestFailedException =>
        tfe.modifyMessage(msg => Some(s"${msg.getOrElse(reason)}\n$details"))
      case other                    =>
        failedStep match {
          case Some(s) => new TestFailedException(_ => Some(s"$reason\n$details"), Some(other), s.pos)
          case None    => other
        }
    }
  }

  private def reasonFor(cause: Throwable): String = {
    val name    = cause.getClass.getSimpleName
    val message = Option(cause.getMessage).map(_.linesIterator.take(3).mkString(" | ")).getOrElse("(no message)")
    cause match {
      case _: TestFailedException => message
      case _                      => s"$name: $message"
    }
  }

  // Read what the browser shows, without letting a broken or closed browser hide the real failure.
  private def pageState(): Seq[String] =
    Try {
      val driver  = Driver.instance
      val heading = driver.findElements(By.cssSelector("h1")).asScala.headOption.map(_.getText.trim)
      val errors  = driver
        .findElements(By.cssSelector(".govuk-error-summary__list li"))
        .asScala
        .map(_.getText.trim)
        .filter(_.nonEmpty)
        .toList

      Seq(
        s"Current URL : ${driver.getCurrentUrl}",
        s"Page title  : ${driver.getTitle}",
        s"Page heading: ${heading.filter(_.nonEmpty).getOrElse("(none)")}"
      ) ++ (if (errors.nonEmpty) Seq(s"Page errors : ${errors.mkString("; ")}") else Nil)
    }.getOrElse(Seq("Current URL : (browser not available)"))
}
