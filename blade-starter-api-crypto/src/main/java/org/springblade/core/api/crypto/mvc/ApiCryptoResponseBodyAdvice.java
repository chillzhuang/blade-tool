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

import com.fasterxml.jackson.annotation.JsonView;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.MethodParameter;
import org.springframework.core.ResolvableType;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.SmartHttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import org.springblade.core.api.crypto.annotation.ApiCrypto;
import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelope;
import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelopeKey;
import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelopeKeyResolver;
import org.springblade.core.api.crypto.exception.ApiCryptoException;
import org.springblade.core.api.crypto.props.ApiCryptoProperties;
import org.springblade.core.tool.jackson.BladeViewResponseAdvice;
import org.springblade.core.tool.utils.ClassUtil;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/**
 * 响应报文加密，作用于标注 {@link ApiCrypto} 的方法或控制器；明文由 MVC 选定的转换器写出后再加密，与明文响应字节一致
 *
 * @author BladeX
 */
@Order(1)
@AutoConfiguration
@ControllerAdvice
@RequiredArgsConstructor
@ConditionalOnProperty(value = ApiCryptoProperties.PREFIX + ".enabled", havingValue = "true", matchIfMissing = true)
public class ApiCryptoResponseBodyAdvice implements ResponseBodyAdvice<Object> {

	private static final String SERIALIZE_FAIL_MESSAGE = "响应报文序列化失败";

	private final ApiCryptoEnvelopeKeyResolver envelopeKeyResolver;
	private final ApiCryptoEnvelope envelope;
	private final ApiCryptoMessageConverters converters;
	private final ObjectProvider<BladeViewResponseAdvice> viewAdviceProvider;

	@Override
	public boolean supports(MethodParameter returnType, @NonNull Class<? extends HttpMessageConverter<?>> converterType) {
		return ClassUtil.isAnnotated(returnType.getMethod(), ApiCrypto.class)
			&& ApiCryptoMessageConverters.supportsEnvelope(converterType);
	}

	@Nullable
	@Override
	public Object beforeBodyWrite(Object body, @NonNull MethodParameter returnType, @NonNull MediaType selectedContentType,
								  @NonNull Class<? extends HttpMessageConverter<?>> selectedConverterType,
								  @NonNull ServerHttpRequest request, @NonNull ServerHttpResponse response) {
		if (body == null) {
			return null;
		}
		ApiCryptoEnvelopeKey key = envelopeKeyResolver.resolve();
		byte[] plain = serialize(body, returnType, selectedContentType, selectedConverterType);
		response.getHeaders().setContentType(MediaType.TEXT_PLAIN);
		return envelope.seal(key, plain);
	}

	/**
	 * 以 MVC 选定的转换器写出明文，目标类型与视图提示均与明文响应同源
	 */
	@SuppressWarnings("unchecked")
	private byte[] serialize(Object body, MethodParameter returnType, MediaType contentType,
							 Class<? extends HttpMessageConverter<?>> converterType) {
		HttpMessageConverter<Object> converter = (HttpMessageConverter<Object>) converters.find(converterType);
		ApiCryptoOutputMessage output = new ApiCryptoOutputMessage();
		try {
			if (converter instanceof SmartHttpMessageConverter<Object> smartConverter) {
				smartConverter.write(body, resolveTargetType(body, returnType), contentType, output,
					resolveWriteHints(body, returnType, contentType, converterType));
			} else {
				converter.write(body, contentType, output);
			}
		} catch (IOException e) {
			throw new ApiCryptoException(SERIALIZE_FAIL_MESSAGE, e);
		}
		return output.toByteArray();
	}

	/**
	 * 目标类型：字符序列按 String 写出，{@code HttpEntity} 与 {@code Optional} 取其泛型实参，与 MVC 的写出判定一致
	 */
	private static ResolvableType resolveTargetType(Object body, MethodParameter returnType) {
		if (body instanceof CharSequence) {
			return ResolvableType.forClass(String.class);
		}
		ResolvableType type = ResolvableType.forMethodParameter(returnType);
		if (Optional.class.isAssignableFrom(type.toClass())) {
			type = type.getGeneric();
		}
		if (HttpEntity.class.isAssignableFrom(type.toClass())) {
			type = type.getGeneric();
		}
		return type;
	}

	/**
	 * 视图提示：{@code @BladeView} 由视图 advice 判定，方法级 {@code @JsonView} 与 MVC 内置 advice 的取值规则一致
	 */
	@Nullable
	private Map<String, Object> resolveWriteHints(Object body, MethodParameter returnType, MediaType contentType,
													Class<? extends HttpMessageConverter<?>> converterType) {
		BladeViewResponseAdvice viewAdvice = viewAdviceProvider.getIfAvailable();
		Map<String, Object> hints = viewAdvice == null ? null
			: viewAdvice.determineWriteHints(body, returnType, contentType, converterType);
		if (hints != null) {
			return hints;
		}
		JsonView jsonView = returnType.getMethodAnnotation(JsonView.class);
		if (jsonView == null || jsonView.value().length != 1) {
			return null;
		}
		return Map.of(JsonView.class.getName(), jsonView.value()[0]);
	}

}
