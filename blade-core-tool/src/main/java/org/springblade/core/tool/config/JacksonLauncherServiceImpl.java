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

import org.springblade.core.auto.service.AutoService;
import org.springblade.core.launch.service.LauncherService;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.Ordered;

import java.util.Properties;

/**
 * 初始化Jackson配置
 *
 * <p>
 * 框架为各传输链路分设首选实现开关，且彼此独立。业务序列化由 Jackson 3 承载，此处逐一
 * 显式锁定，防止下游把任一链路误配回 Jackson 2；覆盖命令式 HTTP、反应式 HTTP、WebSocket 消息、
 * RSocket 与 GraphQL over RSocket，未引入对应模块时多设的键不产生影响。
 * RSocket 的键名不含 json 段，与其余四个不同。
 * </p>
 *
 * @author Chill
 */
@AutoService(LauncherService.class)
public class JacksonLauncherServiceImpl implements LauncherService {

	/**
	 * 各传输链路的首选 JSON 实现开关，全部指向 Jackson 3
	 */
	private static final String[] PREFERRED_MAPPER_KEYS = {
		"spring.http.converters.preferred-json-mapper",
		"spring.http.codecs.preferred-json-mapper",
		"spring.websocket.messaging.preferred-json-mapper",
		"spring.rsocket.preferred-mapper",
		"spring.graphql.rsocket.preferred-json-mapper"
	};

	private static final String JACKSON = "jackson";

	@Override
	public void launcher(SpringApplicationBuilder builder, String appName, String profile) {
		Properties props = System.getProperties();
		for (String key : PREFERRED_MAPPER_KEYS) {
			props.setProperty(key, JACKSON);
		}
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}

}
