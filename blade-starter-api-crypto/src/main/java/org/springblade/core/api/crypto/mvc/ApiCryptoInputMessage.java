/**
 * Copyright (c) 2018-2099, Chill Zhuang 庄骞 (bladejava@qq.com).
 * <p>
 * Licensed under the GNU LESSER GENERAL PUBLIC LICENSE 3.0;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.gnu.org/licenses/lgpl.html
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springblade.core.api.crypto.mvc;

import org.jspecify.annotations.NonNull;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;

import java.io.InputStream;

/**
 * 解密后的请求输入消息，沿用原请求头
 *
 * @author BladeX
 */
public record ApiCryptoInputMessage(InputStream body, HttpHeaders headers) implements HttpInputMessage {

	@NonNull
	@Override
	public InputStream getBody() {
		return body;
	}

	@NonNull
	@Override
	public HttpHeaders getHeaders() {
		return headers;
	}

}
