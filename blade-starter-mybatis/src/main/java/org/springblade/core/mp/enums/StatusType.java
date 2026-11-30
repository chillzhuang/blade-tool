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
package org.springblade.core.mp.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用状态枚举
 *
 * @author Chill
 */
@Getter
@AllArgsConstructor
public enum StatusType {

	/**
	 * 已停用
	 */
	DISABLED("disabled", -1),
	/**
	 * 未激活
	 */
	IN_ACTIVE("inactive", 0),
	/**
	 * 已激活
	 */
	ACTIVE("active", 1),
	;

	final String name;
	final int type;

	/**
	 * 按状态值取枚举
	 *
	 * @param type 状态值
	 * @return StatusType，未匹配返回 null
	 */
	public static StatusType of(Integer type) {
		if (type == null) {
			return null;
		}
		StatusType[] values = StatusType.values();
		for (StatusType statusType : values) {
			if (statusType.type == type) {
				return statusType;
			}
		}
		return null;
	}

}
