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
package org.springblade.core.api.crypto.env;

import org.jspecify.annotations.NonNull;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;

import org.springblade.core.api.crypto.props.ApiCryptoProperties;
import org.springblade.core.auto.annotation.AutoEnvPostProcessor;
import org.springblade.core.launch.utils.PropsUtil;
import org.springblade.core.tool.utils.StringPool;

/**
 * 报文加密环境初始化：报文加密开启时派生 JSON 转换器的 text/plain 支持，业务配置无需声明该键
 *
 * @author BladeX
 */
@AutoEnvPostProcessor
public class ApiCryptoEnvPostProcessor implements EnvironmentPostProcessor, Ordered {

	private static final String CRYPTO_ENABLED_KEY = ApiCryptoProperties.PREFIX + ".enabled";
	/**
	 * 密文请求体以 text/plain 提交，JSON 转换器须声明支持，否则请求在进入解密 advice 前即被拒绝
	 */
	private static final String SUPPORT_TEXT_PLAIN_KEY = "blade.jackson.support-text-plain";

	@Override
	public void postProcessEnvironment(@NonNull ConfigurableEnvironment environment, @NonNull SpringApplication application) {
		// 缺省视为开启，与自动配置的 matchIfMissing 一致；系统属性优先于配置文件，显式关闭的 text/plain 同样被覆盖
		if (environment.getProperty(CRYPTO_ENABLED_KEY, Boolean.class, Boolean.TRUE)) {
			PropsUtil.setProperty(System.getProperties(), SUPPORT_TEXT_PLAIN_KEY, StringPool.TRUE);
		}
	}

	@Override
	public int getOrder() {
		// 晚于配置数据加载，nacos 中的开关同样可见
		return Ordered.LOWEST_PRECEDENCE;
	}

}
