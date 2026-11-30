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
package org.springblade.core.secure.handler;

/**
 * 权限校验通用接口
 *
 * @author Chill
 */
public interface IPermissionHandler {

	/**
	 * 判断角色是否具有接口权限（全量校验）
	 *
	 * @return {boolean}
	 */
	boolean permissionAll();

	/**
	 * 判断角色是否具有接口权限
	 *
	 * @param permission 权限编号
	 * @return {boolean}
	 */
	boolean hasPermission(String permission);

	/**
	 * 判断角色是否持有菜单权限
	 *
	 * @param permission 菜单编号，多个以逗号分隔
	 * @return boolean
	 */
	boolean hasMenu(String permission);

}

