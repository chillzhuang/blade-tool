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

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractJacksonHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.SmartHttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

/**
 * 报文转换器查找，加解密两侧的序列化与 MVC 使用同一转换器实例，视图、脱敏与读写定制一并生效
 *
 * @author BladeX
 */
@RequiredArgsConstructor
public class ApiCryptoMessageConverters {

	private final ObjectProvider<RequestMappingHandlerAdapter> adapterProvider;

	/**
	 * 信封协议只承载 JSON 与文本报文，二进制转换器（文件、字节流）不参与加解密
	 *
	 * @param converterType MVC 选定的转换器类型
	 * @return 是否参与加解密
	 */
	public static boolean supportsEnvelope(Class<?> converterType) {
		return AbstractJacksonHttpMessageConverter.class.isAssignableFrom(converterType)
			|| StringHttpMessageConverter.class.isAssignableFrom(converterType);
	}

	/**
	 * 按 MVC 选定的类型取转换器实例
	 *
	 * @param converterType 转换器类型
	 * @return 转换器
	 */
	public HttpMessageConverter<?> find(Class<?> converterType) {
		return adapterProvider.getObject().getMessageConverters().stream()
			.filter(converterType::isInstance)
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("MVC 转换器链中不存在 " + converterType.getName()));
	}

	/**
	 * JSON 转换器，参数模式的明文反序列化与请求体读取共用
	 *
	 * @return 转换器
	 */
	@SuppressWarnings("unchecked")
	public SmartHttpMessageConverter<Object> json() {
		return adapterProvider.getObject().getMessageConverters().stream()
			.filter(AbstractJacksonHttpMessageConverter.class::isInstance)
			.filter(converter -> converter.getSupportedMediaTypes().contains(MediaType.APPLICATION_JSON))
			.map(converter -> (SmartHttpMessageConverter<Object>) converter)
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("MVC 转换器链中不存在 JSON 转换器"));
	}

}
