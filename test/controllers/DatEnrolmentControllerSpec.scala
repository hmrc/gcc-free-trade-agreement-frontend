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

import base.{AuthorisedAuthConnector, LoginRedirect, UnauthorisedAuthConnector}
import config.FrontendAppConfig
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.Application
import play.api.i18n.{Lang, MessagesApi}
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import uk.gov.hmrc.auth.core.AuthConnector

class DatEnrolmentControllerSpec extends AnyFreeSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    GuiceApplicationBuilder()
      .overrides(bind[AuthConnector].toInstance(AuthorisedAuthConnector))
      .build()

  private lazy val messagesApi = app.injector.instanceOf[MessagesApi]

  private def msg(key: String, args: Any*): String = messagesApi(key, args*)(Lang.defaultLang)

  private lazy val url = routes.DatEnrolmentController.onPageLoad().url

  "DatEnrolment Controller" - {

    "must show the page with an input and a submit button" in {
      val result  = route(app, FakeRequest(GET, url)).get
      val content = contentAsString(result)

      status(result) mustEqual OK
      content must include(msg("datEnrolment.heading"))
      content must include("govuk-input")
      content must include("<button")
      content must not include "datEnrolment."
    }

    "must redirect when an alphanumeric DAT number is submitted" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody("value" -> "AC-SA-8M3-K9P")
      val result  = route(app, request).get

      status(result) mustEqual SEE_OTHER
    }

    "must return a bad request with an error summary and message when nothing is entered" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody("value" -> "")
      val result  = route(app, request).get
      val content = contentAsString(result)

      status(result) mustEqual BAD_REQUEST
      content must include("govuk-error-summary")
      content must include("govuk-error-message")
      content must include(msg("datEnrolment.error.required"))
    }

    "must redirect to sign in when there is no active session" in {
      val application = GuiceApplicationBuilder()
        .overrides(bind[AuthConnector].toInstance(UnauthorisedAuthConnector))
        .build()

      running(application) {
        val appConfig = application.injector.instanceOf[FrontendAppConfig]
        val request   = FakeRequest(GET, url)
        val result    = route(application, request).get

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).get mustEqual LoginRedirect.expectedUrl(appConfig, request.uri)
      }
    }

    "must return a bad request with the format error when the DAT number is not in the correct format" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody("value" -> "random")
      val result  = route(app, request).get
      val content = contentAsString(result)

      status(result) mustEqual BAD_REQUEST
      content must include("govuk-error-summary")
      content must include(msg("datEnrolment.error.invalid"))
    }

    "must show the hint text" in {
      val content = contentAsString(route(app, FakeRequest(GET, url)).get)
      content must include("govuk-hint")
    }

    "must be served at the enter activation code URL" in {
      url must endWith("/enter-activation-code")
    }

    "must accept an activation code entered with spaces and no hyphens" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody("value" -> "AC SA 8M3 K9P")
      status(route(app, request).get) mustEqual SEE_OTHER
    }
  }
}
