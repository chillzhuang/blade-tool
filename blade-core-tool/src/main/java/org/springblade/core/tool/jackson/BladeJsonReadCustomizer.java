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
package org.springblade.core.tool.jackson;

import tools.jackson.databind.json.JsonMapper;

/**
 * 入站读取映射器定制入口
 *
 * <p>
 * Jackson 3 的消息转换器不再开放映射器的运行期改写，入站清洗等读侧扩展改为在转换器
 * 构造期统一装配：容器中的所有实现按序应用到读侧映射器的构建器上，仅影响 HTTP 入站
 * 读取，不触及写侧映射器与容器内共享的主映射器。
 * </p>
 *
 * @author Chill
 */
@FunctionalInterface
public interface BladeJsonReadCustomizer {

	/**
	 * 定制入站读取使用的映射器
	 *
	 * @param builder 读侧映射器构建器
	 */
	void customize(JsonMapper.Builder builder);

}
