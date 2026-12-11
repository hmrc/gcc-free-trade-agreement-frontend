package pages

import models.GccCountry
import play.api.libs.json.JsPath

case object GccCountryPage extends QuestionPage[GccCountry] {

  override def path: JsPath = JsPath \ toString

  override def toString: String = "gccCountry"
}
