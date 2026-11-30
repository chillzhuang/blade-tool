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
package org.springblade.core.tool.utils;

import org.bouncycastle.crypto.digests.SM3Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;

/**
 * SM3摘要与消息认证码工具类。
 *
 * @author BladeX
 */
public class SM3Util {

	/**
	 * 计算摘要。
	 *
	 * @param input 数据
	 * @return 32 字节摘要
	 */
	public static byte[] digest(byte[] input) {
		SM3Digest digest = new SM3Digest();
		digest.update(input, 0, input.length);
		byte[] output = new byte[digest.getDigestSize()];
		digest.doFinal(output, 0);
		return output;
	}

	/**
	 * 计算 HMAC-SM3 消息认证码。
	 *
	 * @param key   密钥
	 * @param input 数据
	 * @return 32 字节认证码
	 */
	public static byte[] hmac(byte[] key, byte[] input) {
		HMac mac = new HMac(new SM3Digest());
		mac.init(new KeyParameter(key));
		mac.update(input, 0, input.length);
		byte[] output = new byte[mac.getMacSize()];
		mac.doFinal(output, 0);
		return output;
	}

}
