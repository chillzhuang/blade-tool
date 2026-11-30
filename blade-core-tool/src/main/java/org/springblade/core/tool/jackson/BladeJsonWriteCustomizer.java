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
 * HTTP 出站写映射器定制接口
 *
 * <p>
 * 写侧映射器由读侧派生，读侧模块一并生效；仅在出站生效的扩展经本接口装配，
 * 按顺序作用于写侧构建器，位于脱敏、大数、空值模块之后，不影响入站与 JsonUtil。
 * </p>
 *
 * @author Chill
 */
@FunctionalInterface
public interface BladeJsonWriteCustomizer {

	/**
	 * 定制写侧映射器
	 *
	 * @param builder 写侧映射器构建器
	 */
	void customize(JsonMapper.Builder builder);

}
