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

import org.springblade.core.tool.jackson.BladeJacksonProperties;
import org.springblade.core.tool.jackson.BladeJavaTimeModule;
import org.springblade.core.tool.jackson.BladeViewAnnotationIntrospector;
import org.springblade.core.tool.utils.DateUtil;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import tools.jackson.core.json.JsonReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;

import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Jackson配置类
 *
 * <p>
 * 业务序列化由 Jackson 3 承载，本类经 {@link JsonMapperBuilderCustomizer} 参与框架
 * JsonMapper Bean 的构建管线，不自建映射器抢占装配。定制项与 {@code JsonUtil} 内置的
 * 映射器保持一致：以 Jackson 2 兼容基线锁住字段声明序等报文契约，再叠加本框架自有约定。
 * </p>
 *
 * @author Chill
 */
@AutoConfiguration
@ConditionalOnClass(JsonMapper.class)
@EnableConfigurationProperties(BladeJacksonProperties.class)
public class JacksonConfiguration {

	@Bean
	public JsonMapperBuilderCustomizer bladeJacksonCustomizer() {
		return new BladeJsonMapperBuilderCustomizer();
	}

	/**
	 * 框架序列化约定的定制器
	 *
	 * <p>
	 * 必须排在所有定制器之后：Spring Boot 自身的定制器以序号 0 执行，且在
	 * use-jackson2-defaults 开启时会关闭 DEFAULT_VIEW_INCLUSION，方向与 @BladeView
	 * 的依赖相反，只有后置执行才能保证视图默认包含不被拨回。
	 * </p>
	 */
	private static class BladeJsonMapperBuilderCustomizer implements JsonMapperBuilderCustomizer, Ordered {

		@Override
		public void customize(JsonMapper.Builder builder) {
			// Jackson 2 兼容基线：锁住字段声明序、入参宽容度等随代际反转的默认值
			builder.configureForJackson2();
			// 视图默认包含：@BladeView 依赖未标注视图的字段默认输出
			builder.enable(MapperFeature.DEFAULT_VIEW_INCLUSION);
			// 宽松读取：允许未转义控制字符、反斜杠转义任意字符、单引号
			builder.enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS,
				JsonReadFeature.ALLOW_BACKSLASH_ESCAPING_ANY_CHARACTER,
				JsonReadFeature.ALLOW_SINGLE_QUOTES);
			// 允许空字符串反序列化为null对象
			builder.enable(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
			// 兼容基线中与本框架约定相反的三项：日期不写时间戳、空对象与未知属性不报错
			builder.disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS);
			builder.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
			builder.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
			// 设置地点为中国
			builder.defaultLocale(Locale.CHINA);
			// 设置为系统默认时区
			builder.defaultTimeZone(TimeZone.getTimeZone(ZoneId.systemDefault()));
			// 序列化时，日期的统一格式
			builder.defaultDateFormat(new SimpleDateFormat(DateUtil.PATTERN_DATETIME, Locale.CHINA));
			// 视图注解内省器，让 Jackson 识别 @BladeView
			builder.annotationIntrospector(new BladeViewAnnotationIntrospector());
			// 日期格式化，模块扫描由框架定制器完成，此处后置注册以覆盖其格式
			builder.addModule(BladeJavaTimeModule.INSTANCE);
		}

		@Override
		public int getOrder() {
			return Ordered.LOWEST_PRECEDENCE;
		}

	}

}
