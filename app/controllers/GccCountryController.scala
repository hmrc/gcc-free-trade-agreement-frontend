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

package controllers

import config.FrontendAppConfig
import controllers.auth.AuthorisedController
import forms.GccCountryFormProvider
import play.api.i18n.I18nSupport
import play.api.mvc.*
import uk.gov.hmrc.auth.core.AuthConnector
import views.html.GccCountryView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class GccCountryController @Inject() (
  val controllerComponents: MessagesControllerComponents,
  formProvider: GccCountryFormProvider,
  view: GccCountryView,
  val authConnector: AuthConnector,
  val appConfig: FrontendAppConfig
)(implicit ec: ExecutionContext)
    extends AuthorisedController
    with I18nSupport {

  val form = formProvider()

  def onPageLoad: Action[AnyContent] = Action.async { implicit request =>
    withAuth {
      Future.successful(Ok(view(form)))
    }
  }

  def onSubmit: Action[AnyContent] = Action.async { implicit request =>
    withAuth {
      Future.successful(
        form
          .bindFromRequest()
          .fold(
            formwithErrors => BadRequest(view(formwithErrors)),
            _ => Redirect(routes.DatEnrolmentController.onPageLoad())
          )
      )
    }
  }
}
