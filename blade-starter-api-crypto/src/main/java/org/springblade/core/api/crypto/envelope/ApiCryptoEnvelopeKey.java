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
package org.springblade.core.api.crypto.envelope;

import org.bouncycastle.util.encoders.Hex;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * 信封密钥，32 字节：前 16 字节为 SM4 密钥，后 16 字节为 HMAC-SM3 密钥，加密与校验不共用密钥
 *
 * @author BladeX
 */
public record ApiCryptoEnvelopeKey(byte[] cipherKey, byte[] macKey) {

	private static final int CIPHER_KEY_LENGTH = 16;
	private static final Pattern KEY_PATTERN = Pattern.compile("^[0-9a-fA-F]{64}$");

	/**
	 * 解析十六进制会话密钥
	 *
	 * @param keyHex 十六进制会话密钥
	 * @return 会话密钥，形态不合法返回 null
	 */
	public static @Nullable ApiCryptoEnvelopeKey parse(@Nullable String keyHex) {
		if (keyHex == null || !KEY_PATTERN.matcher(keyHex).matches()) {
			return null;
		}
		byte[] key = Hex.decode(keyHex);
		return new ApiCryptoEnvelopeKey(Arrays.copyOf(key, CIPHER_KEY_LENGTH), Arrays.copyOfRange(key, CIPHER_KEY_LENGTH, key.length));
	}

}
