package models

import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.radios.RadioItem

sealed trait GccCountry

object GccCountry extends Enumerable.Implicits {

  case object Country1 extends WithName("country1") with GccCountry
  case object Country2 extends WithName("country2") with GccCountry

  val values: Seq[GccCountry] = Seq(
    Country1, Country2
  )

  def options(implicit messages: Messages): Seq[RadioItem] = values.zipWithIndex.map {
    case (value, index) =>
      RadioItem(
        content = Text(messages(s"gccCountry.${value.toString}")),
        value   = Some(value.toString),
        id      = Some(s"value_$index")
      )
  }

  implicit val enumerable: Enumerable[GccCountry] =
    Enumerable(values.map(v => v.toString -> v): _*)
}
