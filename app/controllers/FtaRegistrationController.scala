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
import javax.inject.Inject
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import services.VerifyStatusService
import uk.gov.hmrc.auth.core.AuthConnector
import viewmodels.FtaRegistrationViewModel
import views.html.FtaRegistrationView

import scala.concurrent.{ExecutionContext, Future}

class FtaRegistrationController @Inject() (
  val controllerComponents: MessagesControllerComponents,
  view: FtaRegistrationView,
  verifyStatusService: VerifyStatusService,
  val authConnector: AuthConnector,
  val appConfig: FrontendAppConfig
)(implicit ec: ExecutionContext)
    extends AuthorisedController
    with I18nSupport {

  def onPageLoad(pod: Option[String]): Action[AnyContent] = Action.async { implicit request =>
    withAuth {
      val details = pod.flatMap { podReference =>
        FtaRegistrationViewModel.fromResponse(verifyStatusService.verifyStatus(podReference))
      }

      Future.successful(details match {
        case Some(exporter) => Ok(view(exporter, isSuperuser = false))
        case None           => Redirect(routes.PodNotFoundController.onPageLoad(pod))
      })
    }
  }
}
