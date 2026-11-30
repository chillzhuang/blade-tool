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
import org.jspecify.annotations.Nullable;

import org.springframework.beans.BeanUtils;
import org.springframework.core.MethodParameter;
import org.springframework.core.ResolvableType;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import org.springblade.core.api.crypto.annotation.ApiCrypto;
import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelope;
import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelopeKeyResolver;
import org.springblade.core.api.crypto.props.ApiCryptoProperties;
import org.springblade.core.tool.utils.ConvertUtil;
import org.springblade.core.tool.utils.StringUtil;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;

/**
 * 参数模式解密，作用于标注 {@link ApiCrypto} 的方法参数；明文经 MVC 的 JSON 转换器读取，简单类型按参数名取值
 *
 * @author BladeX
 */
@RequiredArgsConstructor
public class ApiCryptoArgumentResolver implements HandlerMethodArgumentResolver {

	private static final ResolvableType VALUES_TYPE = ResolvableType.forClassWithGenerics(Map.class, String.class, Object.class);

	private final ApiCryptoProperties properties;
	private final ApiCryptoEnvelopeKeyResolver envelopeKeyResolver;
	private final ApiCryptoEnvelope envelope;
	private final ApiCryptoMessageConverters converters;

	@Override
	public boolean supportsParameter(MethodParameter parameter) {
		return parameter.hasParameterAnnotation(ApiCrypto.class);
	}

	@Nullable
	@Override
	public Object resolveArgument(@NonNull MethodParameter parameter, ModelAndViewContainer mavContainer,
								  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) throws IOException {
		String text = webRequest.getParameter(properties.getParamName());
		if (StringUtil.isBlank(text)) {
			return null;
		}
		byte[] plain = envelope.open(envelopeKeyResolver.resolve(), text);
		Class<?> parameterType = parameter.getParameterType();
		// 前端把整组参数加密为一个对象，简单类型的参数按参数名从对象中取值
		if (BeanUtils.isSimpleProperty(parameterType)) {
			Map<String, Object> values = read(plain, VALUES_TYPE);
			return ConvertUtil.convert(values.get(parameter.getParameterName()), parameterType);
		}
		return read(plain, ResolvableType.forMethodParameter(parameter));
	}

	@SuppressWarnings("unchecked")
	private <T> T read(byte[] plain, ResolvableType type) throws IOException {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		return (T) converters.json().read(type, new ApiCryptoInputMessage(new ByteArrayInputStream(plain), headers), null);
	}

}
