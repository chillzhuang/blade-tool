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
import org.springframework.http.HttpOutputMessage;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * 内存中的响应输出消息，承接转换器写出的明文字节
 *
 * @author BladeX
 */
public final class ApiCryptoOutputMessage implements HttpOutputMessage {

	private final ByteArrayOutputStream body = new ByteArrayOutputStream();
	private final HttpHeaders headers = new HttpHeaders();

	@NonNull
	@Override
	public OutputStream getBody() {
		return body;
	}

	@NonNull
	@Override
	public HttpHeaders getHeaders() {
		return headers;
	}

	public byte[] toByteArray() {
		return body.toByteArray();
	}

}
