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

import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import tools.jackson.core.JsonGenerator;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.ser.BeanPropertyWriter;
import tools.jackson.databind.ser.ValueSerializerModifier;
import tools.jackson.databind.ser.std.NullSerializer;

import java.time.OffsetDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import static org.springblade.core.tool.constant.BladeConstant.DB_PRIMARY_KEY;

/**
 * jackson 默认值为 null 时的处理
 * <p>
 * 主要是为了避免 app 端出现null导致闪退
 * <p>
 * 规则：
 * number -1
 * string ""
 * date ""
 * boolean false
 * array []
 * bean {}
 * 类型不可知 null
 *
 * @author L.cm
 */
public class BladeBeanSerializerModifier extends ValueSerializerModifier {
	@Override
	public List<BeanPropertyWriter> changeProperties(
		SerializationConfig config, BeanDescription.Supplier beanDesc,
		List<BeanPropertyWriter> beanProperties) {
		// 循环所有的beanPropertyWriter
		beanProperties.forEach(writer -> {
			// 如果已经有 null 序列化处理如注解：@JsonSerialize(nullsUsing = xxx) 跳过
			if (writer.hasNullSerializer()) {
				return;
			}
			JavaType type = writer.getType();
			// 泛型擦除为 Object 或显式声明为 Object，实际类型不可知，写出零值会与调用方按具体泛型反序列化的目标类型冲突
			// 此处须显式分配序列化器，跳过的字段会落到全局默认空值序列化器上被写成空字符串
			if (type.isJavaLangObject()) {
				writer.assignNullSerializer(NullSerializer.instance);
				return;
			}
			Class<?> clazz = type.getRawClass();
			if (type.isTypeOrSubTypeOf(Number.class)) {
				// 如果字段名为 id，则跳过 null 序列化处理
				if (StringUtil.equalsIgnoreCase(DB_PRIMARY_KEY, writer.getName())) {
					return;
				}
				writer.assignNullSerializer(NullValueSerializers.NUMBER_SERIALIZER);
			} else if (type.isTypeOrSubTypeOf(Boolean.class)) {
				writer.assignNullSerializer(NullValueSerializers.BOOLEAN_SERIALIZER);
			} else if (type.isTypeOrSubTypeOf(Character.class)) {
				writer.assignNullSerializer(NullValueSerializers.STRING_SERIALIZER);
			} else if (type.isTypeOrSubTypeOf(String.class)) {
				writer.assignNullSerializer(NullValueSerializers.STRING_SERIALIZER);
			} else if (type.isArrayType() || clazz.isArray() || type.isTypeOrSubTypeOf(Collection.class)) {
				writer.assignNullSerializer(NullValueSerializers.ARRAY_SERIALIZER);
			} else if (type.isTypeOrSubTypeOf(OffsetDateTime.class)) {
				writer.assignNullSerializer(NullValueSerializers.STRING_SERIALIZER);
			} else if (type.isTypeOrSubTypeOf(Date.class) || type.isTypeOrSubTypeOf(TemporalAccessor.class)) {
				writer.assignNullSerializer(NullValueSerializers.STRING_SERIALIZER);
			} else {
				writer.assignNullSerializer(NullValueSerializers.OBJECT_SERIALIZER);
			}
		});
		return super.changeProperties(config, beanDesc, beanProperties);
	}

	public interface NullValueSerializers {

		ValueSerializer<Object> STRING_SERIALIZER = new ValueSerializer<Object>() {
			@Override
			public void serialize(Object value, JsonGenerator gen, SerializationContext ctxt) {
				gen.writeString(StringPool.EMPTY);
			}
		};

		ValueSerializer<Object> NUMBER_SERIALIZER = new ValueSerializer<Object>() {
			@Override
			public void serialize(Object value, JsonGenerator gen, SerializationContext ctxt) {
				gen.writeNumber(StringUtil.INDEX_NOT_FOUND);
			}
		};

		ValueSerializer<Object> BOOLEAN_SERIALIZER = new ValueSerializer<Object>() {
			@Override
			public void serialize(Object value, JsonGenerator gen, SerializationContext ctxt) {
				gen.writeBoolean(false);
			}
		};

		ValueSerializer<Object> ARRAY_SERIALIZER = new ValueSerializer<Object>() {
			@Override
			public void serialize(Object value, JsonGenerator gen, SerializationContext ctxt) {
				gen.writeStartArray();
				gen.writeEndArray();
			}
		};

		ValueSerializer<Object> OBJECT_SERIALIZER = new ValueSerializer<Object>() {
			@Override
			public void serialize(Object value, JsonGenerator gen, SerializationContext ctxt) {
				gen.writeStartObject();
				gen.writeEndObject();
			}
		};

	}

}
