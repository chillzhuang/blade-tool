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
package org.springblade.core.api.crypto.envelope;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import org.springblade.core.api.crypto.constant.ApiCryptoConstant;
import org.springblade.core.api.crypto.exception.ApiCryptoException;
import org.springblade.core.tool.utils.WebUtil;

/**
 * 信封密钥解析器，从当前请求头解封会话密钥并按请求记忆
 *
 * @author BladeX
 */
@RequiredArgsConstructor
public class ApiCryptoEnvelopeKeyResolver {

	private static final String MISSING_MESSAGE = "会话密钥缺失或无效，请检查 " + ApiCryptoConstant.KEY_HEADER + " 请求头";

	private final ApiCryptoEnvelope envelope;

	/**
	 * 当前请求的会话密钥
	 *
	 * @return 会话密钥
	 */
	public ApiCryptoEnvelopeKey resolve() {
		HttpServletRequest request = WebUtil.getRequest();
		if (request == null) {
			throw new ApiCryptoException(MISSING_MESSAGE);
		}
		if (request.getAttribute(ApiCryptoConstant.ENVELOPE_KEY_ATTRIBUTE) instanceof ApiCryptoEnvelopeKey cached) {
			return cached;
		}
		ApiCryptoEnvelopeKey key = envelope.unwrap(request.getHeader(ApiCryptoConstant.KEY_HEADER));
		if (key == null) {
			throw new ApiCryptoException(MISSING_MESSAGE);
		}
		request.setAttribute(ApiCryptoConstant.ENVELOPE_KEY_ATTRIBUTE, key);
		return key;
	}

}
