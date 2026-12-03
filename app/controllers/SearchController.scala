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

import forms.SearchFormProvider
import javax.inject.Inject
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.auth.core.{AuthConnector, AuthorisedFunctions}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.SearchView

import scala.concurrent.{ExecutionContext, Future}

class SearchController @Inject() (
  val controllerComponents: MessagesControllerComponents,
  formProvider: SearchFormProvider,
  view: SearchView,
  val authConnector: AuthConnector
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with AuthorisedFunctions
    with I18nSupport {

  private val form = formProvider()

  def onPageLoad(): Action[AnyContent] = Action.async { implicit request =>
    authorised() {
      Future.successful(Ok(view(form, None)))
    }
  }

  def onSubmit(): Action[AnyContent] = Action.async { implicit request =>
    authorised() {
      Future.successful(
        form
          .bindFromRequest()
          .fold(
            formWithErrors => BadRequest(view(formWithErrors, None)),
            podReference => Redirect(routes.FtaRegistrationController.onPageLoad(Some(podReference)))
          )
      )
    }
  }
}
