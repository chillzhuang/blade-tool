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
package org.springblade.core.secure.provider;

import lombok.Data;
import org.springblade.core.tool.utils.Func;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * 权限菜单类
 *
 * @author Chill
 */
@Data
public class PermissionMenu implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	private Long id;

	/**
	 * 菜单父主键
	 */
	private Long parentId;

	/**
	 * 菜单编号
	 */
	private String code;

	/**
	 * 菜单名称
	 */
	private String name;

	/**
	 * 菜单别名
	 */
	private String alias;

	/**
	 * 请求地址
	 */
	private String path;

	/**
	 * 菜单资源
	 */
	private String source;

	/**
	 * 组件资源
	 */
	private String component;

	/**
	 * 排序
	 */
	private Integer sort;

	/**
	 * 菜单类型
	 */
	private Integer category;

	/**
	 * 操作按钮类型
	 */
	private Integer action;

	/**
	 * 是否打开新页面
	 */
	private Integer isOpen;

	/**
	 * 备注
	 */
	private String remark;

	/**
	 * 是否已删除
	 */
	private Integer isDeleted;


	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		PermissionMenu other = (PermissionMenu) obj;
		return Func.equals(this.getId(), other.getId());
	}

	@Override
	public int hashCode() {
		return Objects.hash(id, parentId, code);
	}


}
