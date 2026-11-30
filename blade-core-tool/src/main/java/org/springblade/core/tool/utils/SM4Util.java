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

import org.bouncycastle.crypto.BufferedBlockCipher;
import org.bouncycastle.crypto.CipherParameters;
import org.bouncycastle.crypto.engines.SM4Engine;
import org.bouncycastle.crypto.modes.CBCBlockCipher;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.crypto.params.ParametersWithIV;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Hex;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.Security;
import java.util.Arrays;

/**
 * SM4对称加密、解密工具类。
 *
 * @author BladeX
 */
public class SM4Util {

	static {
		Security.addProvider(new BouncyCastleProvider());
	}

	/**
	 * SM4 密钥长度，必须为 16 字节（128 位）。
	 */
	private static final int KEY_LENGTH = 16;

	/**
	 * CBC 模式初始向量长度，与分组长度一致。
	 */
	private static final int IV_LENGTH = 16;

	/**
	 * 生成一个随机的 SM4 密钥。
	 *
	 * @return 16进制编码的密钥字符串
	 */
	public static String generateKey() {
		byte[] key = new byte[KEY_LENGTH];
		new SecureRandom().nextBytes(key);
		return Hex.toHexString(key);
	}

	/**
	 * 使用SM4算法加密文本。
	 *
	 * @param input 待加密的文本
	 * @param key   16进制编码的密钥
	 * @return 16进制编码的加密后字符串
	 */
	public static String encrypt(String input, String key) {
		if (StringUtil.isAnyBlank(input, key)) {
			return null;
		}
		byte[] keyBytes = Hex.decode(key);
		byte[] inputBytes = input.getBytes(StandardCharsets.UTF_8);
		byte[] encryptedBytes = encrypt(inputBytes, keyBytes);
		return (encryptedBytes != null) ? Hex.toHexString(encryptedBytes) : null;
	}

	/**
	 * 使用SM4算法加密数据。
	 *
	 * @param input 待加密的字节数组
	 * @param key   密钥字节数组
	 * @return 加密后的字节数组
	 */
	public static byte[] encrypt(byte[] input, byte[] key) {
		if (input == null || key == null) {
			return null;
		}
		checkKey(key);
		return process(new PaddedBufferedBlockCipher(new SM4Engine()), true, new KeyParameter(key), input);
	}

	/**
	 * 使用SM4算法以CBC模式加密数据。
	 *
	 * @param input 待加密的字节数组
	 * @param key   密钥字节数组
	 * @param iv    初始向量，16 字节
	 * @return 加密后的字节数组
	 */
	public static byte[] encrypt(byte[] input, byte[] key, byte[] iv) {
		if (input == null || key == null || iv == null) {
			return null;
		}
		checkKey(key);
		checkIv(iv);
		return process(new PaddedBufferedBlockCipher(CBCBlockCipher.newInstance(new SM4Engine())), true,
			new ParametersWithIV(new KeyParameter(key), iv), input);
	}

	/**
	 * 使用SM4算法解密文本。
	 *
	 * @param encrypted 16进制编码的加密字符串
	 * @param key       16进制编码的密钥
	 * @return 解密后的原文
	 */
	public static String decrypt(String encrypted, String key) {
		if (StringUtil.isAnyBlank(encrypted, key)) {
			return null;
		}
		byte[] keyBytes = Hex.decode(key);
		byte[] encryptedBytes = Hex.decode(encrypted);
		byte[] decryptedBytes = decrypt(encryptedBytes, keyBytes);
		return (decryptedBytes != null) ? new String(decryptedBytes, StandardCharsets.UTF_8) : null;
	}

	/**
	 * 使用SM4算法解密数据。
	 *
	 * @param encrypted 待解密的字节数组
	 * @param key       密钥字节数组
	 * @return 解密后的字节数组
	 */
	public static byte[] decrypt(byte[] encrypted, byte[] key) {
		if (encrypted == null || key == null) {
			return null;
		}
		checkKey(key);
		return process(new PaddedBufferedBlockCipher(new SM4Engine()), false, new KeyParameter(key), encrypted);
	}

	/**
	 * 使用SM4算法以CBC模式解密数据。
	 *
	 * @param encrypted 待解密的字节数组
	 * @param key       密钥字节数组
	 * @param iv        初始向量，16 字节
	 * @return 解密后的字节数组
	 */
	public static byte[] decrypt(byte[] encrypted, byte[] key, byte[] iv) {
		if (encrypted == null || key == null || iv == null) {
			return null;
		}
		checkKey(key);
		checkIv(iv);
		return process(new PaddedBufferedBlockCipher(CBCBlockCipher.newInstance(new SM4Engine())), false,
			new ParametersWithIV(new KeyParameter(key), iv), encrypted);
	}

	private static void checkKey(byte[] key) {
		if (key.length != KEY_LENGTH) {
			throw new IllegalArgumentException("SM4 key must be 16 bytes long.");
		}
	}

	private static void checkIv(byte[] iv) {
		if (iv.length != IV_LENGTH) {
			throw new IllegalArgumentException("SM4 iv must be 16 bytes long.");
		}
	}

	/**
	 * 执行填充分组运算，失败返回 null
	 */
	private static byte[] process(BufferedBlockCipher cipher, boolean forEncryption, CipherParameters params, byte[] input) {
		try {
			cipher.init(forEncryption, params);
			byte[] output = new byte[cipher.getOutputSize(input.length)];
			int processedLength = cipher.processBytes(input, 0, input.length, output, 0);
			int finalLength = cipher.doFinal(output, processedLength);
			return Arrays.copyOf(output, processedLength + finalLength);
		} catch (Exception e) {
			return null;
		}
	}

}
