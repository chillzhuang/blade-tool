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
package org.springblade.core.api.crypto.constant;

/**
 * 报文加密常量
 *
 * @author BladeX
 */
public interface ApiCryptoConstant {

	/**
	 * 会话密钥请求头，值为 SM2 公钥加密后的会话密钥
	 */
	String KEY_HEADER = "Blade-Crypto-Key";

	/**
	 * 会话密钥在请求属性中的键
	 */
	String ENVELOPE_KEY_ATTRIBUTE = "org.springblade.core.api.crypto.envelopeKey";

	/**
	 * 参数模式的默认参数名
	 */
	String DEFAULT_PARAM_NAME = "data";

}
