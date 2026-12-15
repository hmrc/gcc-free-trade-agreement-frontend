package viewmodels.checkAnswers

import controllers.routes
import models.{CheckMode, UserAnswers}
import pages.DatEnrolmentPage
import play.api.i18n.Messages
import play.twirl.api.HtmlFormat
import uk.gov.hmrc.govukfrontend.views.viewmodels.summarylist.SummaryListRow
import viewmodels.govuk.summarylist._
import viewmodels.implicits._

object DatEnrolmentSummary  {

  def row(answers: UserAnswers)(implicit messages: Messages): Option[SummaryListRow] =
    answers.get(DatEnrolmentPage).map {
      answer =>

        SummaryListRowViewModel(
          key     = "datEnrolment.checkYourAnswersLabel",
          value   = ValueViewModel(HtmlFormat.escape(answer).toString),
          actions = Seq(
            ActionItemViewModel("site.change", routes.DatEnrolmentController.onPageLoad(CheckMode).url)
              .withVisuallyHiddenText(messages("datEnrolment.change.hidden"))
          )
        )
    }
}
