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
package org.springblade.core.tool.config;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.jackson.BladeJacksonProperties;
import org.springblade.core.tool.jackson.BladeJsonReadCustomizer;
import org.springblade.core.tool.jackson.BladeJsonWriteCustomizer;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.jackson.MappingApiJacksonHttpMessageConverter;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.format.FormatterRegistry;
import org.springframework.format.datetime.DateFormatter;
import org.springframework.http.converter.AbstractJacksonHttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.HttpMessageConverters;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.ListIterator;

/**
 * 消息配置类
 *
 * @author Chill
 */
@Slf4j
@AutoConfiguration
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MessageConfiguration implements WebMvcConfigurer {

	private final ObjectProvider<JsonMapper> jsonMapperProvider;
	private final BladeJacksonProperties properties;
	private final ObjectProvider<BladeJsonReadCustomizer> readCustomizers;
	private final ObjectProvider<BladeJsonWriteCustomizer> writeCustomizers;

	/**
	 * 使用 JACKSON 作为JSON MessageConverter
	 *
	 * <p>
	 * 经列表终配器在默认链构建完成后原地替换 JSON 与 String 转换器，其余原样保留；
	 * 不用槽位式 withJsonConverter，避免被后置执行的 Boot 转换器定制器重新占位。
	 * </p>
	 */
	@Override
	public void configureMessageConverters(HttpMessageConverters.ServerBuilder builder) {
		builder.configureMessageConvertersList(converters -> {
			MappingApiJacksonHttpMessageConverter bladeJson =
				new MappingApiJacksonHttpMessageConverter(buildReadMapper(), properties, writeCustomizers.orderedStream().toList());
			boolean jsonReplaced = false;
			ListIterator<HttpMessageConverter<?>> iterator = converters.listIterator();
			while (iterator.hasNext()) {
				HttpMessageConverter<?> converter = iterator.next();
				if (converter instanceof AbstractJacksonHttpMessageConverter) {
					iterator.set(bladeJson);
					jsonReplaced = true;
				} else if (converter instanceof StringHttpMessageConverter) {
					iterator.set(new StringHttpMessageConverter(StandardCharsets.UTF_8));
				}
			}
			// 默认链中没有 Jackson 3 转换器，说明 JsonMapper Bean 缺席或首选实现属性被覆盖，
			// Jackson 2 的自动配置可能仍在接管。把 Blade 转换器插到队首兜底，并以 WARN 暴露
			if (!jsonReplaced) {
				log.warn("默认转换器链中未发现 Jackson 3 转换器，Jackson 2 的自动配置可能仍在接管，"
					+ "已将 Blade 转换器置于队首兜底。请执行 mvn dependency:tree "
					+ "-Dincludes='org.springframework.boot:spring-boot-jackson2' 定位引入路径并补充排除");
				converters.addFirst(bladeJson);
			}
		});
	}

	/**
	 * 构建入站读取映射器
	 *
	 * <p>
	 * 在容器主映射器基础上应用全部读侧定制（如 XSS 入站清洗）。清洗只应作用于外部入站报文：
	 * 主映射器同时被 RestTemplate 与 Feign 的响应解码复用，服务间调用的对端可信，
	 * 故读侧扩展在此隔离，不回写容器 Bean；主映射器缺席时回退 JsonUtil 同源构建。
	 * </p>
	 */
	private JsonMapper buildReadMapper() {
		JsonMapper jsonMapper = jsonMapperProvider.getIfAvailable(() -> JsonUtil.getInstance(properties));
		JsonMapper.Builder builder = jsonMapper.rebuild();
		readCustomizers.orderedStream().forEach(customizer -> customizer.customize(builder));
		return builder.build();
	}

	/**
	 * 日期格式化
	 */
	@Override
	public void addFormatters(FormatterRegistry registry) {
		registry.addFormatter(new DateFormatter(DateUtil.PATTERN_DATE));
		registry.addFormatter(new DateFormatter(DateUtil.PATTERN_DATETIME));
	}

}
