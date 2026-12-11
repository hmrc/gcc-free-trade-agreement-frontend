package forms

import javax.inject.Inject

import forms.mappings.Mappings
import play.api.data.Form
import models.GccCountry

class GccCountryFormProvider @Inject() extends Mappings {

  def apply(): Form[GccCountry] =
    Form(
      "value" -> enumerable[GccCountry]("gccCountry.error.required")
    )
}
