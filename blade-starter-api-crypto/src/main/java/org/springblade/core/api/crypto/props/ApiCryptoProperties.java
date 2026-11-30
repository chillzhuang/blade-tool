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
package org.springblade.core.api.crypto.props;

import lombok.Getter;
import lombok.Setter;

import org.springframework.boot.context.properties.ConfigurationProperties;

import org.springblade.core.api.crypto.constant.ApiCryptoConstant;

/**
 * 报文加密配置
 *
 * @author BladeX
 */
@Getter
@Setter
@ConfigurationProperties(ApiCryptoProperties.PREFIX)
public class ApiCryptoProperties {

	public static final String PREFIX = "blade.api.crypto";

	/**
	 * 是否开启报文加密
	 */
	private Boolean enabled = Boolean.TRUE;

	/**
	 * 参数模式的参数名，例如：/user?data=密文
	 */
	private String paramName = ApiCryptoConstant.DEFAULT_PARAM_NAME;

}
