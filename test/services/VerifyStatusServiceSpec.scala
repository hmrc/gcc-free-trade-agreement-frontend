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

package services

import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers

class VerifyStatusServiceSpec extends AnyFreeSpec with Matchers {

  private val service = new VerifyStatusService()

  "VerifyStatusService" - {

    "must generate references in the format POD plus 12 digits" in {
      service.generateActivePodReference()          must fullyMatch regex "^POD[0-9]{12}$"
      service.generateInactivePodReference()        must fullyMatch regex "^POD[0-9]{12}$"
      service.generateActiveNoHistoryPodReference() must fullyMatch regex "^POD[0-9]{12}$"
    }

    "must return an active exporter with several periods for an active reference" in {
      val response = service.verifyStatus(service.generateActivePodReference())
      response.matchFound mustBe true
      response.currentRegistrationStatus mustBe Some("VALID")
      response.registrationValidityPeriods.size mustBe 3
    }

    "must return an inactive exporter for an inactive reference" in {
      val response = service.verifyStatus(service.generateInactivePodReference())
      response.matchFound mustBe true
      response.currentRegistrationStatus mustBe Some("NOT_VALID")
    }

    "must return an active exporter with a single period for the no-history reference" in {
      val response = service.verifyStatus(service.generateActiveNoHistoryPodReference())
      response.matchFound mustBe true
      response.registrationValidityPeriods.size mustBe 1
    }

    "must return no match for any other reference" in {
      service.verifyStatus("POD123456789012").matchFound mustBe false
    }
  }
}
