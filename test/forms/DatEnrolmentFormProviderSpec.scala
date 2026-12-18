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

package forms

import forms.behaviours.StringFieldBehaviours
import play.api.data.FormError

class DatEnrolmentFormProviderSpec extends StringFieldBehaviours {

  val requiredKey = "datEnrolment.error.required"
  val invalidKey  = "datEnrolment.error.invalid"

  val form = new DatEnrolmentFormProvider()()

  ".value" - {

    val fieldName = "value"

    behave like mandatoryField(
      form,
      fieldName,
      requiredError = FormError(fieldName, requiredKey)
    )

    val validCases = Seq(
      "AC-SA-8M3-K9P"    -> "AC-SA-8M3-K9P",
      "ACSA8M3K9P"       -> "AC-SA-8M3-K9P",
      "AC SA 8M3 K9P"    -> "AC-SA-8M3-K9P",
      "AC-SA 8M3 K9P"    -> "AC-SA-8M3-K9P",
      "ac sa 8m3 k9p"    -> "AC-SA-8M3-K9P",
      "  AC-SA-8M3-K9P " -> "AC-SA-8M3-K9P",
      "AC\u00A0SA8M3K9P" -> "AC-SA-8M3-K9P",
      "XX-SA-8M3-K9P"    -> "XX-SA-8M3-K9P",
      "qa sa 8m3 k9p"    -> "QA-SA-8M3-K9P"
    )

    validCases.foreach { case (input, expected) =>
      s"must bind '$input' as '$expected'" in {
        val result = form.bind(Map(fieldName -> input))

        result.errors mustBe empty
        result.value mustEqual Some(expected)
      }
    }

    val invalidCases = Seq(
      "random",
      "AC-SA-8M3",
      "AC SA 8M3",
      "AC-SA-8M3-K9PX",
      "AC-SA-8M3-K9!",
      "12-SA-8M3-K9P",
      "A-SA-8M3-K9P"
    )

    invalidCases.foreach { input =>
      s"must reject '$input' with the invalid format error" in {
        val result = form.bind(Map(fieldName -> input))

        result.errors.map(e => (e.key, e.message)) mustEqual Seq((fieldName, invalidKey))
      }
    }
  }
}
