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

    "must bind a DAT number in the correct format" in {
      form.bind(Map(fieldName -> "AC-SA-8M3-K9P")).value mustEqual Some("AC-SA-8M3-K9P")
    }

    "must convert lower case to upper case and trim spaces" in {
      form.bind(Map(fieldName -> "  ac-sa-8m3-k9p ")).value mustEqual Some("AC-SA-8M3-K9P")
    }

    Seq(
      "random",
      "AC-SA-8M3",
      "ACSA8M3K9P",
      "AC-SA-8M3-K9",
      "AC-SA-8M3-K9PX",
      "AC_SA_8M3_K9P",
      "AC-SA 8M3-K9P",
      "AC-SA-8M3-K9!"
    ).foreach { invalid =>
      s"must reject '$invalid'" in {
        form.bind(Map(fieldName -> invalid)).errors mustEqual Seq(
          FormError(fieldName, invalidKey, Seq("^[A-Z0-9]{2}-[A-Z0-9]{2}-[A-Z0-9]{3}-[A-Z0-9]{3}$"))
        )
      }
    }
  }
}
