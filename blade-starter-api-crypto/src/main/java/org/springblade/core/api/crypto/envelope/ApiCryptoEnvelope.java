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

import org.bouncycastle.util.encoders.DecoderException;
import org.bouncycastle.util.encoders.Hex;
import org.jspecify.annotations.Nullable;

import org.springblade.core.api.crypto.exception.ApiCryptoException;
import org.springblade.core.tool.utils.SM2Util;
import org.springblade.core.tool.utils.SM3Util;
import org.springblade.core.tool.utils.SM4Util;
import org.springblade.core.tool.utils.StringUtil;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

/**
 * 报文信封，SM2 解封会话密钥，报文以 SM4-CBC 加解密并以 HMAC-SM3 标签保证完整性
 *
 * @author BladeX
 */
public class ApiCryptoEnvelope {

	private static final int IV_LENGTH = 16;
	private static final int BLOCK_LENGTH = 16;
	private static final int TAG_LENGTH = 32;
	private static final int MIN_PAYLOAD_LENGTH = IV_LENGTH + BLOCK_LENGTH + TAG_LENGTH;
	private static final String OPEN_FAIL_MESSAGE = "报文解密失败，请检查会话密钥与密文";
	private static final String SEAL_FAIL_MESSAGE = "报文加密失败";

	private final String publicKey;
	private final String privateKey;
	private final SecureRandom random = new SecureRandom();

	public ApiCryptoEnvelope(@Nullable String publicKey, @Nullable String privateKey) {
		this.publicKey = publicKey;
		this.privateKey = privateKey;
	}

	/**
	 * 解封会话密钥
	 *
	 * @param wrappedKey SM2 公钥加密后的会话密钥
	 * @return 会话密钥，密文或密钥形态不合法返回 null
	 */
	public @Nullable ApiCryptoEnvelopeKey unwrap(@Nullable String wrappedKey) {
		if (StringUtil.isBlank(wrappedKey)) {
			return null;
		}
		return ApiCryptoEnvelopeKey.parse(SM2Util.decrypt(wrappedKey, publicKey, privateKey));
	}

	/**
	 * 拆解报文，先验签再解密
	 *
	 * @param key     会话密钥
	 * @param payload 十六进制报文，IV、密文、认证标签依次拼接
	 * @return 明文字节
	 */
	public byte[] open(ApiCryptoEnvelopeKey key, @Nullable String payload) {
		byte[] data = decode(payload);
		int bodyLength = data.length - TAG_LENGTH;
		byte[] body = Arrays.copyOf(data, bodyLength);
		byte[] tag = Arrays.copyOfRange(data, bodyLength, data.length);
		// 被篡改的密文不进入分组解密与填充校验
		if (!MessageDigest.isEqual(SM3Util.hmac(key.macKey(), body), tag)) {
			throw new ApiCryptoException(OPEN_FAIL_MESSAGE);
		}
		byte[] iv = Arrays.copyOf(body, IV_LENGTH);
		byte[] cipher = Arrays.copyOfRange(body, IV_LENGTH, bodyLength);
		byte[] plain = SM4Util.decrypt(cipher, key.cipherKey(), iv);
		if (plain == null) {
			throw new ApiCryptoException(OPEN_FAIL_MESSAGE);
		}
		return plain;
	}

	/**
	 * 封装报文，加密后附认证标签
	 *
	 * @param key     会话密钥
	 * @param payload 明文字节
	 * @return 十六进制报文，IV、密文、认证标签依次拼接
	 */
	public String seal(ApiCryptoEnvelopeKey key, byte[] payload) {
		byte[] iv = new byte[IV_LENGTH];
		random.nextBytes(iv);
		byte[] cipher = SM4Util.encrypt(payload, key.cipherKey(), iv);
		if (cipher == null) {
			throw new ApiCryptoException(SEAL_FAIL_MESSAGE);
		}
		byte[] body = Arrays.copyOf(iv, IV_LENGTH + cipher.length);
		System.arraycopy(cipher, 0, body, IV_LENGTH, cipher.length);
		return Hex.toHexString(body) + Hex.toHexString(SM3Util.hmac(key.macKey(), body));
	}

	private static byte[] decode(@Nullable String payload) {
		if (payload == null) {
			throw new ApiCryptoException(OPEN_FAIL_MESSAGE);
		}
		byte[] data;
		try {
			data = Hex.decode(payload);
		} catch (DecoderException e) {
			throw new ApiCryptoException(OPEN_FAIL_MESSAGE, e);
		}
		if (data.length < MIN_PAYLOAD_LENGTH) {
			throw new ApiCryptoException(OPEN_FAIL_MESSAGE);
		}
		return data;
	}

}
