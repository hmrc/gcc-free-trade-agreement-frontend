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
import models.GccCountry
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

class GccCountryControllerSpec extends AnyFreeSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    GuiceApplicationBuilder()
      .overrides(bind[AuthConnector].toInstance(AuthorisedAuthConnector))
      .build()

  private lazy val messagesApi = app.injector.instanceOf[MessagesApi]

  private def msg(key: String, args: Any*): String = messagesApi(key, args*)(Lang.defaultLang)

  private lazy val url = routes.GccCountryController.onPageLoad().url

  "GccCountry Controller" - {

    "must show the page with one unselected radio per option" in {
      val result  = route(app, FakeRequest(GET, url)).get
      val content = contentAsString(result)

      status(result) mustEqual OK
      content must include(msg("gccCountry.heading"))
      content must include("Bahrain")
      content must include("Kuwait")
      content must include("Oman")
      content must include("Qatar")
      content must include("Saudi Arabia")
      content must include("United Arab Emirates")
      """type="radio"""".r.findAllIn(content).length mustEqual GccCountry.values.size
      content must not include "checked"
      content must not include "gccCountry."
    }

    "must redirect when a valid option is submitted" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody("value" -> GccCountry.values.head.toString)
      val result  = route(app, request).get

      status(result) mustEqual SEE_OTHER
    }

    "must return a bad request with an error summary and message when nothing is selected" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody()
      val result  = route(app, request).get
      val content = contentAsString(result)

      status(result) mustEqual BAD_REQUEST
      content must include("govuk-error-summary")
      content must include("govuk-error-message")
      content must include(msg("gccCountry.error.required"))
    }

    "must return a bad request when an unknown option is submitted" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody("value" -> "invalid")
      val result  = route(app, request).get

      status(result) mustEqual BAD_REQUEST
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

    "must redirect to the DAT enrolment page when a valid country is submitted" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody("value" -> GccCountry.values.head.toString)
      val result  = route(app, request).get

      status(result) mustEqual SEE_OTHER
      redirectLocation(result) mustEqual Some(routes.DatEnrolmentController.onPageLoad().url)
    }

    "must not redirect when nothing is selected" in {
      val request = FakeRequest(POST, url).withFormUrlEncodedBody()
      val result  = route(app, request).get

      status(result) mustEqual BAD_REQUEST
      redirectLocation(result) mustEqual None
    }
  }
}
