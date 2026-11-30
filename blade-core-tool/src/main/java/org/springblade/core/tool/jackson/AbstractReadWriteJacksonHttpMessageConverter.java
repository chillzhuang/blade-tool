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
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractJacksonHttpMessageConverter;
import tools.jackson.core.PrettyPrinter;
import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Optional;

/**
 * 分读写的 json 消息 处理器
 *
 * <p>
 * 读取用父类持有的读侧映射器，写出经 {@link #customizeWriter} 替换为写侧映射器产出的 writer：
 * 父类的 writeInternal 以该 writer 创建 generator 并完成写出，编码、前缀等流程全部沿用父类，
 * 无需复制写出路径。视图、容器类型与 SSE 缩进三项配置须从入参回读后在写侧 writer 上重建。
 * </p>
 *
 * @author L.cm
 */
public abstract class AbstractReadWriteJacksonHttpMessageConverter extends AbstractJacksonHttpMessageConverter<JsonMapper> {

	private final JsonMapper writeMapper;
	private final PrettyPrinter ssePrettyPrinter;

	protected AbstractReadWriteJacksonHttpMessageConverter(JsonMapper readMapper, JsonMapper writeMapper, List<MediaType> supportedMediaTypes) {
		super(readMapper, supportedMediaTypes.toArray(new MediaType[0]));
		this.writeMapper = writeMapper;
		setDefaultCharset(Charsets.UTF_8);
		DefaultPrettyPrinter prettyPrinter = new DefaultPrettyPrinter();
		prettyPrinter.indentObjectsWith(new DefaultIndenter("  ", "\ndata:"));
		this.ssePrettyPrinter = prettyPrinter;
	}

	@NonNull
	@Override
	protected ObjectWriter customizeWriter(ObjectWriter writer, @Nullable JavaType javaType, @Nullable MediaType contentType) {
		SerializationConfig config = writer.getConfig();
		Class<?> activeView = config.getActiveView();
		// 出站另挂大数转字符串与空值转换，故改由写侧映射器产出 writer
		ObjectWriter target = (activeView != null ? this.writeMapper.writerWithView(activeView) : this.writeMapper.writer());
		// 与父类的写出判定保持一致：容器与 Optional 类型须显式指定根类型
		if (javaType != null && (javaType.isContainerType() || javaType.isTypeOrSubTypeOf(Optional.class))) {
			target = target.forType(javaType);
		}
		if (contentType != null && contentType.isCompatibleWith(MediaType.TEXT_EVENT_STREAM)
			&& config.isEnabled(SerializationFeature.INDENT_OUTPUT)) {
			target = target.with(this.ssePrettyPrinter);
		}
		return target;
	}

}
