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

import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers
import org.scalatestplus.play.guice.GuiceOneAppPerSuite
import play.api.i18n.{Lang, MessagesApi}
import play.api.test.FakeRequest
import play.api.test.Helpers.*

class PodNotFoundControllerSpec extends AnyFreeSpec with Matchers with GuiceOneAppPerSuite {

  private lazy val messagesApi                     = app.injector.instanceOf[MessagesApi]
  private def msg(key: String, args: Any*): String = messagesApi(key, args*)(Lang.defaultLang)

  private val pod = "POD123456789012"

  private def pageFor(podNumber: String) =
    route(app, FakeRequest(GET, routes.PodNotFoundController.onPageLoad(Some(podNumber)).url)).get

  private def page = pageFor(pod)

  "PodNotFound Controller" - {
    "must return OK and show the heading, the POD number and the guidance" in {
      val content = contentAsString(page)

      status(page) mustEqual OK
      content must include(msg("podNotFound.heading"))
      content must include(pod)
      content must include(msg("podNotFound.line2"))
    }

    "must link back to the search page" in {
      val content = contentAsString(page)

      content must include(msg("podNotFound.searchAgain"))
      content must include(s"""href="${routes.SearchController.onPageLoad().url}"""")
    }

    "must not show the Manage users link to a normal user" in {
      contentAsString(page) must not include msg("site.manageEnrolments")
    }

    "must show the POD number in bold within the sentence, ending with a full stop" in {
      val content = contentAsString(pageFor("POD123456789123"))

      content must include("""<span class="govuk-!-font-weight-bold">POD123456789123</span>.""")
    }

    "must escape a malicious POD value" in {
      val content = contentAsString(pageFor("<script>"))

      content must not include "<script>"
    }
  }
}
