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
package org.springblade.core.tenant;

import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.beans.factory.SmartInitializingSingleton;

import java.util.ArrayList;
import java.util.List;

/**
 * 租户信息处理器
 *
 * @author Chill
 */
@Slf4j
@RequiredArgsConstructor
public class BladeTenantHandler implements TenantLineHandler, SmartInitializingSingleton {

	private final BladeTenantProperties properties;

	/**
	 * 按前缀自动纳入的表，启动完成后由实体映射信息填充
	 */
	private final List<String> autoTables = new ArrayList<>();

	/**
	 * 获取租户ID
	 *
	 * @return 租户ID
	 */
	@Override
	public Expression getTenantId() {
		return new StringValue(Func.toStr(TenantUtil.getTenantId(), properties.getDefaultTenantId()));
	}

	/**
	 * 获取租户字段名称
	 *
	 * @return 租户字段名称
	 */
	@Override
	public String getTenantIdColumn() {
		return properties.getColumn();
	}

	/**
	 * 过滤租户表
	 *
	 * @param tableName 表名
	 * @return 是否忽略, true:表示忽略，false:需要解析并拼接多租户条件
	 */
	@Override
	public boolean ignoreTable(String tableName) {
		if (BladeTenantHolder.isIgnore()) {
			return true;
		}
		if (TenantUtil.isIgnore()) {
			return true;
		}
		return !(
			(
				(!properties.getTables().isEmpty() && properties.getTables().contains(tableName))
					|| properties.getBladeTables().contains(tableName)
					|| autoTables.contains(tableName)
			)
				&& StringUtil.isNotBlank(TenantUtil.getTenantId())
		);
	}

	@Override
	public void afterSingletonsInstantiated() {
		if (properties.getAutoPrefixes().isEmpty()) {
			return;
		}
		// 以实体映射信息判定租户字段，没有该字段的表（如随父记录回收的派生表）不会被追加条件
		for (TableInfo tableInfo : TableInfoHelper.getTableInfos()) {
			String tableName = tableInfo.getTableName();
			if (properties.getAutoPrefixes().stream().noneMatch(tableName::startsWith)) {
				continue;
			}
			boolean hasTenantColumn = tableInfo.getFieldList().stream().map(TableFieldInfo::getColumn).anyMatch(properties.getColumn()::equals);
			if (hasTenantColumn) {
				autoTables.add(tableName);
			}
		}
	}
}
