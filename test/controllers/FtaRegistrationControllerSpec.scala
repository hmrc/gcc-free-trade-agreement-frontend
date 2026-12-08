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
import services.VerifyStatusService
import uk.gov.hmrc.auth.core.AuthConnector

class FtaRegistrationControllerSpec extends AnyFreeSpec with Matchers with GuiceOneAppPerSuite {

  override def fakeApplication(): Application =
    GuiceApplicationBuilder()
      .overrides(bind[AuthConnector].toInstance(AuthorisedAuthConnector))
      .build()

  private lazy val service     = app.injector.instanceOf[VerifyStatusService]
  private lazy val messagesApi = app.injector.instanceOf[MessagesApi]

  private def msg(key: String, args: Any*): String = messagesApi(key, args*)(Lang.defaultLang)

  private def page(pod: Option[String]) =
    route(app, FakeRequest(GET, routes.FtaRegistrationController.onPageLoad(pod).url)).get

  "FtaRegistration Controller" - {
    "must be served at the exporter details URL" in {
      routes.FtaRegistrationController.onPageLoad(None).url must endWith("/exporter-details")
    }

    "must show an active exporter with registration history" in {
      val pod     = service.generateActivePodReference()
      val result  = page(Some(pod))
      val content = contentAsString(result)

      status(result) mustEqual OK
      content must include(msg("ftaRegistration.heading", pod))
      content must include(msg("ftaRegistration.status.active"))
      content must include(msg("ftaRegistration.history.heading"))
      content must include("1 September 2026")
      content must include("24 April 2026")
      content must not include msg("ftaRegistration.history.none")
      content must include("""<caption class="govuk-table__caption govuk-table__caption--m">""")
      content must not include s"""<h2 class="govuk-heading-m">${msg("ftaRegistration.history.heading")}</h2>"""
    }

    "must show an inactive exporter with only two summary rows" in {
      val pod     = service.generateInactivePodReference()
      val result  = page(Some(pod))
      val content = contentAsString(result)

      status(result) mustEqual OK
      content must include(msg("ftaRegistration.status.inactive"))
      "govuk-summary-list__key".r.findAllIn(content).length mustEqual 2
      content must include("31 March 2025")
      content must include("""<caption class="govuk-table__caption govuk-table__caption--m">""")
      content must not include s"""<h2 class="govuk-heading-m">${msg("ftaRegistration.history.heading")}</h2>"""
    }

    "must show an active exporter with no registration history" in {
      val pod     = service.generateActiveNoHistoryPodReference()
      val content = contentAsString(page(Some(pod)))

      content must include(msg("ftaRegistration.history.none"))
      content must include(msg("ftaRegistration.searchAnother"))
      content must include(s"""href="${routes.SearchController.onPageLoad().url}"""")
      content must include(s"""<h2 class="govuk-heading-m">${msg("ftaRegistration.history.heading")}</h2>""")
      content must not include "<caption"
    }

    "must put the POD number in the page title" in {
      val pod     = service.generateActivePodReference()
      val content = contentAsString(page(Some(pod)))

      content must include regex ("(?s)<title[^>]*>\\s*" + msg("ftaRegistration.title", pod))
    }

    "must redirect to the not found page for an unknown POD number" in {
      val pod    = "POD123456789012"
      val result = page(Some(pod))

      status(result) mustEqual SEE_OTHER
      redirectLocation(result) mustEqual Some(routes.PodNotFoundController.onPageLoad(Some(pod)).url)
    }

    "must redirect to the not found page when no POD number is given" in {
      val result = page(None)

      status(result) mustEqual SEE_OTHER
      redirectLocation(result) mustEqual Some(routes.PodNotFoundController.onPageLoad(None).url)
    }

    "must not show the Manage users link to a normal user" in {
      val content = contentAsString(page(Some(service.generateActivePodReference())))

      content must not include msg("site.manageEnrolments")
    }

    "must show the search for another POD number link under the history table" in {
      val pod     = service.generateActivePodReference()
      val content = contentAsString(page(Some(pod)))

      content must include(msg("ftaRegistration.searchAnother"))
      content must include(s"""href="${routes.SearchController.onPageLoad().url}"""")
    }

    "must not show raw message keys on the page" in {
      val content = contentAsString(page(Some(service.generateActivePodReference())))

      content must not include "ftaRegistration."
    }

    "must not show raw message keys on the inactive page" in {
      val result  = page(Some(service.generateInactivePodReference()))
      val content = contentAsString(result)

      status(result) mustEqual OK
      content must include(msg("ftaRegistration.status.inactive"))
      content must not include "ftaRegistration."
    }

    "must show the company name label only once" in {
      val content = contentAsString(page(Some(service.generateActivePodReference())))
      val label   = msg("ftaRegistration.companyName")

      content must include(label)
      content.split(label, -1).length - 1 mustEqual 1
    }

    "must show the company name label only once for an inactive exporter" in {
      val content = contentAsString(page(Some(service.generateInactivePodReference())))
      val label   = msg("ftaRegistration.companyName")

      content must include(label)
      content.split(label, -1).length - 1 mustEqual 1
    }

    "must redirect to sign in, preserving the searched POD, when there is no active session" in {
      val application = GuiceApplicationBuilder()
        .overrides(bind[AuthConnector].toInstance(UnauthorisedAuthConnector))
        .build()

      running(application) {
        val appConfig    = application.injector.instanceOf[FrontendAppConfig]
        val podReference = application.injector.instanceOf[VerifyStatusService].generateActivePodReference()
        val request      = FakeRequest(GET, routes.FtaRegistrationController.onPageLoad(Some(podReference)).url)
        val result       = route(application, request).get

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).get mustEqual LoginRedirect.expectedUrl(appConfig, request.uri)
      }
    }
  }
}
