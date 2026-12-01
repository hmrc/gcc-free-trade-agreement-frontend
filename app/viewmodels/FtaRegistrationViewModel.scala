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
import play.api.i18n.Messages

import java.time.LocalDate
import java.time.format.DateTimeFormatter

case class RegistrationHistoryRow(activeFrom: String, activeUntil: String)

case class FtaRegistrationViewModel(
  podNumber: String,
  companyName: String,
  isActive: Boolean,
  activeFrom: Option[String],
  activeUntil: Option[String],
  history: Seq[RegistrationHistoryRow]
)

object FtaRegistrationViewModel {

  private val openEnded = LocalDate.of(9999, 12, 31)

  def fromResponse(response: VerifyStatusResponse)(implicit messages: Messages): Option[FtaRegistrationViewModel] =
    if (!response.matchFound) {
      None
    } else {
      for {
        pod     <- response.podReference
        company <- response.exporterCompanyName
      } yield {
        val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", messages.lang.locale)

        def formatStart(date: String): String = LocalDate.parse(date).format(formatter)

        def formatEnd(date: Option[String]): String =
          date.map(LocalDate.parse) match {
            case Some(d) if d != openEnded => d.format(formatter)
            case _                         => messages("ftaRegistration.noEndDate")
          }

        val validPeriods = response.registrationValidityPeriods
          .collect { case RegistrationValidityPeriod("VALID", from, to) => (from, to) }
          .sortBy(_._1)
        
        val isActive = response.currentRegistrationStatus.contains("VALID")
        
        val (current, past) =
          if (isActive) (validPeriods.lastOption, validPeriods.dropRight(1))
          else (None, validPeriods)
          
          FtaRegistrationViewModel(
            podNumber   = pod,
            companyName = company,
            isActive    = isActive,
            activeFrom  = current.map { case (from, _) => formatStart(from) },
            activeUntil = current.map {case (_, to) => formatEnd(to) },
            history     = past.map {case (from, to) => RegistrationHistoryRow(formatStart(from), formatEnd(to)) }
          )
      }
    }
}
