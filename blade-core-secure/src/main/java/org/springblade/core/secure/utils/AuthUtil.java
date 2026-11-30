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
package org.springblade.core.secure.utils;

import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.CollectionUtil;
import org.springblade.core.tool.utils.Func;

/**
 * 认证工具类
 * <p>
 * 管理员判定以本类为准：isAdmin 同时覆盖超级管理员与租户管理员
 *
 * @author Chill
 */
public class AuthUtil extends SecureUtil {

	/**
	 * 是否为超级管理员
	 *
	 * @return boolean
	 */
	public static boolean isAdministrator() {
		return hasRole(RoleConstant.ADMINISTRATOR);
	}

	/**
	 * 是否为管理员，包含超级管理员与租户管理员
	 *
	 * @return boolean
	 */
	public static boolean isAdmin() {
		return hasRole(RoleConstant.ADMIN) || isAdministrator();
	}

	/**
	 * 当前用户是否持有指定角色
	 *
	 * @param role 角色别名
	 * @return boolean
	 */
	private static boolean hasRole(String role) {
		return CollectionUtil.contains(Func.toStrArray(getUserRole()), role);
	}

}
