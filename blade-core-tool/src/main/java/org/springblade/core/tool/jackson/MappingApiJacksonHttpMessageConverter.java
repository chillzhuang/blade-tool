/**
 * Copyright (c) 2018-2099, DreamLu 卢春梦 (qq596392912@gmail.com).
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
package org.springblade.core.tool.jackson;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springblade.core.tool.utils.Charsets;
import org.springframework.core.ResolvableType;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.util.StreamUtils;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 针对 api 服务对 pc、android、ios 处理的 分读写的 jackson 处理
 *
 * <p>
 * 1. app 端上报数据是 使用 readMapper
 * 2. 返回给 app 端的数据使用 writeMapper
 * 3. 如果是返回字符串，直接响应，不做 json 处理
 * </p>
 *
 * @author L.cm
 */
public class MappingApiJacksonHttpMessageConverter extends AbstractReadWriteJacksonHttpMessageConverter {

	@Nullable
	private String jsonPrefix;

	public MappingApiJacksonHttpMessageConverter(JsonMapper readMapper, BladeJacksonProperties properties) {
		this(readMapper, properties, List.of());
	}

	public MappingApiJacksonHttpMessageConverter(JsonMapper readMapper, BladeJacksonProperties properties,
												 List<BladeJsonWriteCustomizer> writeCustomizers) {
		super(readMapper, buildWriteMapper(readMapper, properties, writeCustomizers), initMediaType(properties));
	}

	private static List<MediaType> initMediaType(BladeJacksonProperties properties) {
		List<MediaType> supportedMediaTypes = new ArrayList<>();
		supportedMediaTypes.add(MediaType.APPLICATION_JSON);
		supportedMediaTypes.add(new MediaType("application", "*+json"));
		// 支持 text 文本，用于报文签名
		if (Boolean.TRUE.equals(properties.getSupportTextPlain())) {
			supportedMediaTypes.add(MediaType.TEXT_PLAIN);
		}
		return supportedMediaTypes;
	}

	/**
	 * 由读侧映射器派生写侧映射器，展示层模块按开关挂载
	 *
	 * <p>
	 * Jackson 3 的映射器不可变，出站定制统一经 rebuild 后由模块贡献；写侧定制在 Blade 自身模块之后应用。
	 * </p>
	 */
	private static JsonMapper buildWriteMapper(JsonMapper readMapper, BladeJacksonProperties properties,
											   List<BladeJsonWriteCustomizer> writeCustomizers) {
		JsonMapper.Builder builder = readMapper.rebuild();
		// 大数字 转 字符串
		if (Boolean.TRUE.equals(properties.getBigNumToString())) {
			builder.addModule(BladeNumberModule.INSTANCE);
		}
		// null 处理
		if (Boolean.TRUE.equals(properties.getNullToEmpty())) {
			builder.addModule(new SimpleModule("BladeNullValueModule")
				.setSerializerModifier(new BladeBeanSerializerModifier())
				.setDefaultNullValueSerializer(BladeBeanSerializerModifier.NullValueSerializers.STRING_SERIALIZER));
		}
		writeCustomizers.forEach(customizer -> customizer.customize(builder));
		return builder.build();
	}

	@Override
	protected void writeInternal(@NonNull Object object, @NonNull ResolvableType resolvableType, @NonNull HttpOutputMessage outputMessage,
								 @Nullable Map<String, Object> hints) throws IOException, HttpMessageNotWritableException {
		// 如果是字符串，直接写出
		if (object instanceof String text) {
			Charset defaultCharset = this.getDefaultCharset();
			Charset charset = defaultCharset == null ? Charsets.UTF_8 : defaultCharset;
			StreamUtils.copy(text, charset, outputMessage.getBody());
		} else {
			super.writeInternal(object, resolvableType, outputMessage, hints);
		}
	}

	/**
	 * Specify a custom prefix to use for this view's JSON output.
	 * Default is none.
	 *
	 * @param jsonPrefix jsonPrefix
	 * @see #setPrefixJson
	 */
	public void setJsonPrefix(@Nullable String jsonPrefix) {
		this.jsonPrefix = jsonPrefix;
	}

	/**
	 * Indicate whether the JSON output by this view should be prefixed with ")]}', ". Default is false.
	 * <p>Prefixing the JSON string in this manner is used to help prevent JSON Hijacking.
	 * The prefix renders the string syntactically invalid as a script so that it cannot be hijacked.
	 * This prefix should be stripped before parsing the string as JSON.
	 *
	 * @param prefixJson prefixJson
	 * @see #setJsonPrefix
	 */
	public void setPrefixJson(boolean prefixJson) {
		this.jsonPrefix = (prefixJson ? ")]}', " : null);
	}

	@Override
	protected void writePrefix(@NonNull JsonGenerator generator, @NonNull Object object) {
		if (this.jsonPrefix != null) {
			generator.writeRaw(this.jsonPrefix);
		}
	}

}
