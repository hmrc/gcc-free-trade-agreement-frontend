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

package base

import config.FrontendAppConfig

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object LoginRedirect {

  def expectedUrl(appConfig: FrontendAppConfig, requestUri: String): String =
    s"${appConfig.loginUrl}?continue=${URLEncoder.encode(appConfig.loginContinueUrl + requestUri, StandardCharsets.UTF_8)}"
}
