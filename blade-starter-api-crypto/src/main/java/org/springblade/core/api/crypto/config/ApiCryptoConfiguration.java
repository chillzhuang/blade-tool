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
package org.springblade.core.api.crypto.config;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelope;
import org.springblade.core.api.crypto.props.ApiCryptoProperties;
import org.springblade.core.api.crypto.mvc.ApiCryptoArgumentResolver;
import org.springblade.core.api.crypto.mvc.ApiCryptoMessageConverters;
import org.springblade.core.api.crypto.envelope.ApiCryptoEnvelopeKeyResolver;

import java.util.List;

/**
 * 报文加密自动配置，装配信封、密钥解析器、转换器查找与参数模式解析器；advice 与异常翻译器为独立自动配置
 *
 * @author BladeX
 */
@AutoConfiguration
@RequiredArgsConstructor
@EnableConfigurationProperties(ApiCryptoProperties.class)
@ConditionalOnProperty(value = ApiCryptoProperties.PREFIX + ".enabled", havingValue = "true", matchIfMissing = true)
public class ApiCryptoConfiguration implements WebMvcConfigurer {

	/**
	 * SM2 密钥对为部署级单值，与认证模块共用 blade.auth 下的配置，按键名读取
	 */
	private static final String TRANSPORT_PUBLIC_KEY = "blade.auth.public-key";
	private static final String TRANSPORT_PRIVATE_KEY = "blade.auth.private-key";

	private final ApiCryptoProperties properties;
	private final ObjectProvider<ApiCryptoEnvelopeKeyResolver> envelopeKeyResolverProvider;
	private final ObjectProvider<ApiCryptoEnvelope> envelopeProvider;
	private final ObjectProvider<ApiCryptoMessageConverters> convertersProvider;

	@Bean
	@ConditionalOnMissingBean
	public ApiCryptoEnvelope apiCryptoEnvelope(Environment environment) {
		return new ApiCryptoEnvelope(environment.getProperty(TRANSPORT_PUBLIC_KEY), environment.getProperty(TRANSPORT_PRIVATE_KEY));
	}

	@Bean
	@ConditionalOnMissingBean
	public ApiCryptoEnvelopeKeyResolver apiCryptoEnvelopeKeyResolver(ApiCryptoEnvelope envelope) {
		return new ApiCryptoEnvelopeKeyResolver(envelope);
	}

	@Bean
	@ConditionalOnMissingBean
	public ApiCryptoMessageConverters apiCryptoMessageConverters(ObjectProvider<RequestMappingHandlerAdapter> adapterProvider) {
		return new ApiCryptoMessageConverters(adapterProvider);
	}

	@Override
	public void addArgumentResolvers(List<HandlerMethodArgumentResolver> argumentResolvers) {
		argumentResolvers.add(new ApiCryptoArgumentResolver(properties, envelopeKeyResolverProvider.getObject(),
			envelopeProvider.getObject(), convertersProvider.getObject()));
	}

}
