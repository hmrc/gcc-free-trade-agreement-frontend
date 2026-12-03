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

package viewmodels

import models.{RegistrationValidityPeriod, VerifyStatusResponse}
import org.scalatest.OptionValues
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.i18n.{Lang, Messages, MessagesApi, MessagesImpl}

class FtaRegistrationViewModelSpec extends AnyFreeSpec with Matchers with OptionValues with GuiceOneAppPerSuite {

  private implicit lazy val messages: Messages =
    MessagesImpl(Lang.defaultLang, app.injector.instanceOf[MessagesApi])

  private def response(status: String, periods: Seq[RegistrationValidityPeriod]) =
    VerifyStatusResponse(
      matchFound = true,
      exporterCompanyName = Some("Example Exporter Ltd"),
      podReference = Some("POD111111123456"),
      currentRegistrationStatus = Some(status),
      registrationValidityPeriods = periods
    )

  "FtaRegistrationViewModel.fromResponse" - {

    "must use the latest VALID period as current and earlier VALID periods as history when active" in {
      val result = FtaRegistrationViewModel
        .fromResponse(
          response(
            "VALID",
            Seq(
              RegistrationValidityPeriod("VALID", "2026-01-01", Some("2026-04-24")),
              RegistrationValidityPeriod("NOT_VALID", "2026-06-01", Some("2026-08-31")),
              RegistrationValidityPeriod("VALID", "2026-09-01", Some("9999-12-31"))
            )
          )
        )
        .value

      result.isActive mustBe true
      result.activeFrom mustBe Some("1 September 2026")
      result.activeUntil mustBe Some("No end date")
      result.history mustBe Seq(RegistrationHistoryRow("1 January 2026", "24 April 2026"))
    }

    "must have no current period and all VALID periods as history when inactive" in {
      val result = FtaRegistrationViewModel
        .fromResponse(
          response(
            "NOT_VALID",
            Seq(
              RegistrationValidityPeriod("VALID", "2024-01-01", Some("2025-03-31")),
              RegistrationValidityPeriod("NOT_VALID", "2025-04-01", Some("9999-12-31"))
            )
          )
        )
        .value

      result.isActive mustBe false
      result.activeFrom mustBe None
      result.activeUntil mustBe None
      result.history mustBe Seq(RegistrationHistoryRow("1 January 2024", "31 March 2025"))
    }

    "must have an empty history for a single VALID period" in {
      val result = FtaRegistrationViewModel
        .fromResponse(
          response(
            "VALID",
            Seq(
              RegistrationValidityPeriod("VALID", "2026-01-01", Some("9999-12-31"))
            )
          )
        )
        .value

      result.history mustBe empty
      result.activeFrom mustBe Some("1 January 2026")
    }

    "must never include NOT_VALID periods in the history" in {
      val result = FtaRegistrationViewModel
        .fromResponse(
          response(
            "VALID",
            Seq(
              RegistrationValidityPeriod("NOT_VALID", "2025-01-01", Some("2025-12-31")),
              RegistrationValidityPeriod("VALID", "2026-01-01", Some("9999-12-31"))
            )
          )
        )
        .value

      result.history mustBe empty
    }

    "must sort periods by start date" in {
      val result = FtaRegistrationViewModel
        .fromResponse(
          response(
            "VALID",
            Seq(
              RegistrationValidityPeriod("VALID", "2026-09-01", Some("9999-12-31")),
              RegistrationValidityPeriod("VALID", "2026-01-01", Some("2026-04-24"))
            )
          )
        )
        .value

      result.activeFrom mustBe Some("1 September 2026")
      result.history.map(_.activeFrom) mustBe Seq("1 January 2026")
    }

    "must return None when there is no match" in {
      val noMatch = VerifyStatusResponse(matchFound = false, matchNotFoundReason = Some("not found"))
      FtaRegistrationViewModel.fromResponse(noMatch) mustBe None
    }
  }
}
