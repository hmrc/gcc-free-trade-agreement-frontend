package forms

import javax.inject.Inject

import forms.mappings.Mappings
import play.api.data.Form

class DatEnrolmentFormProvider @Inject() extends Mappings {

  def apply(): Form[String] =
    Form(
      "value" -> text("datEnrolment.error.required")
        .verifying(maxLength(100, "datEnrolment.error.length"))
    )
}
