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

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.MethodParameter;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdvice;

import org.springblade.core.api.crypto.annotation.ApiCrypto;
import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelope;
import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelopeKeyResolver;
import org.springblade.core.api.crypto.props.ApiCryptoProperties;
import org.springblade.core.tool.utils.Charsets;
import org.springblade.core.tool.utils.ClassUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Type;

/**
 * 请求报文解密，作用于标注 {@link ApiCrypto} 的方法或控制器中的 {@link org.springframework.web.bind.annotation.RequestBody} 参数
 *
 * @author BladeX
 */
@Order(1)
@AutoConfiguration
@ControllerAdvice
@RequiredArgsConstructor
@ConditionalOnProperty(value = ApiCryptoProperties.PREFIX + ".enabled", havingValue = "true", matchIfMissing = true)
public class ApiCryptoRequestBodyAdvice implements RequestBodyAdvice {

	private final ApiCryptoEnvelopeKeyResolver envelopeKeyResolver;
	private final ApiCryptoEnvelope envelope;

	@Override
	public boolean supports(MethodParameter methodParameter, @NonNull Type targetType, @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
		return ClassUtil.isAnnotated(methodParameter.getMethod(), ApiCrypto.class)
			&& ApiCryptoMessageConverters.supportsEnvelope(converterType);
	}

	@Override
	public Object handleEmptyBody(Object body, @NonNull HttpInputMessage inputMessage, @NonNull MethodParameter parameter,
								  @NonNull Type targetType, @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
		return body;
	}

	@NonNull
	@Override
	public HttpInputMessage beforeBodyRead(HttpInputMessage inputMessage, @NonNull MethodParameter parameter,
										   @NonNull Type targetType, @NonNull Class<? extends HttpMessageConverter<?>> converterType) throws IOException {
		byte[] plain = envelope.open(envelopeKeyResolver.resolve(), StreamUtils.copyToString(inputMessage.getBody(), Charsets.UTF_8));
		return new ApiCryptoInputMessage(new ByteArrayInputStream(plain), inputMessage.getHeaders());
	}

	@NonNull
	@Override
	public Object afterBodyRead(@NonNull Object body, @NonNull HttpInputMessage inputMessage, @NonNull MethodParameter parameter,
								@NonNull Type targetType, @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
		return body;
	}

}
