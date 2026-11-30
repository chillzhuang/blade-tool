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

import org.bouncycastle.asn1.gm.GMNamedCurves;
import org.bouncycastle.asn1.x9.X9ECParameters;
import org.bouncycastle.crypto.AsymmetricCipherKeyPair;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.crypto.generators.ECKeyPairGenerator;
import org.bouncycastle.crypto.params.*;
import org.bouncycastle.crypto.signers.SM2Signer;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.util.encoders.Hex;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.security.Security;
import java.util.regex.Pattern;

/**
 * SM2加密、解密、签名和验证工具类。
 *
 * @author BladeX
 */
public class SM2Util {
	public final static String ENCRYPT_PREFIX = "04";

	/**
	 * 密文形态：可省 04 前缀，C1 与 C3 固定 96 字节，C2 至少 1 字节
	 */
	private static final Pattern CIPHER_PATTERN = Pattern.compile("^(?:04)?[0-9a-fA-F]{194,}$");

	static {
		Security.addProvider(new BouncyCastleProvider());
	}

	private static final ECDomainParameters DOMAIN_PARAMS;

	static {
		X9ECParameters spec = GMNamedCurves.getByName("sm2p256v1");
		DOMAIN_PARAMS = new ECDomainParameters(spec.getCurve(), spec.getG(), spec.getN(), spec.getH());
	}

	/**
	 * 生成SM2密钥对。
	 *
	 * @return 密钥对（公钥和私钥）
	 */
	public static AsymmetricCipherKeyPair generateKeyPair() {
		ECKeyPairGenerator generator = new ECKeyPairGenerator();
		generator.init(new ECKeyGenerationParameters(DOMAIN_PARAMS, new SecureRandom()));
		return generator.generateKeyPair();
	}


	/**
	 * 使用SM2算法加密文本。
	 *
	 * @param input     文本数据
	 * @param publicKey 公钥
	 * @return 加密后的数据
	 */
	public static byte[] encrypt(String input, String publicKey) {
		return encrypt(input, stringToPublicKey(publicKey));
	}

	/**
	 * 使用SM2算法加密文本。
	 *
	 * @param input     文本数据
	 * @param publicKey 公钥
	 * @return 加密后的数据
	 */
	public static byte[] encrypt(String input, ECPublicKeyParameters publicKey) {
		try {
			SM2Engine engine = new SM2Engine();
			engine.init(true, new ParametersWithRandom(publicKey, new SecureRandom()));
			byte[] inputBytes = input.getBytes();
			return engine.processBlock(inputBytes, 0, inputBytes.length);
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * 使用SM2算法解密数据。
	 *
	 * @param encrypted  加密的数据
	 * @param privateKey 私钥
	 * @return 解密后的文本
	 */
	public static String decrypt(String encrypted, String privateKey) {
		return decrypt(Hex.decode(encrypted), privateKey);
	}

	/**
	 * 使用SM2算法解密数据。
	 *
	 * @param encrypted  加密的数据
	 * @param privateKey 私钥
	 * @return 解密后的文本
	 */
	public static String decrypt(byte[] encrypted, String privateKey) {
		return decrypt(encrypted, stringToPrivateKey(privateKey));
	}

	/**
	 * 使用SM2算法解密数据。
	 *
	 * @param encrypted  加密的数据
	 * @param privateKey 私钥
	 * @return 解密后的文本
	 */
	public static String decrypt(byte[] encrypted, ECPrivateKeyParameters privateKey) {
		try {
			SM2Engine engine = new SM2Engine();
			engine.init(false, privateKey);
			byte[] decryptedBytes = engine.processBlock(encrypted, 0, encrypted.length);
			return new String(decryptedBytes);
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * 根据密钥对生成解密字符串。
	 *
	 * @param encrypted  加密的数据
	 * @param publicKey  公钥，仅用于判定密钥是否已配置
	 * @param privateKey 私钥
	 * @return 解密后的字符串，失败返回空串
	 */
	public static String decrypt(String encrypted, String publicKey, String privateKey) {
		// 密钥有空或密文形态不合法均视为无效密文，十六进制解码异常不穿透到调用方
		if (StringUtil.isAnyBlank(publicKey, privateKey) || !isCipherText(encrypted)) {
			return StringPool.EMPTY;
		}
		// 以 04 开头的密文无法区分是未压缩点标识还是省略标识后恰为 04 的 x 坐标首字节，先按前者解密，失败再按后者补齐重试
		boolean prefixed = StringUtil.startsWithIgnoreCase(encrypted, ENCRYPT_PREFIX);
		String decrypted = SM2Util.decrypt(prefixed ? encrypted : ENCRYPT_PREFIX + encrypted, privateKey);
		if (decrypted == null && prefixed) {
			decrypted = SM2Util.decrypt(ENCRYPT_PREFIX + encrypted, privateKey);
		}
		// 完整性由 C3 摘要在解密阶段校验，失败即为无效密文
		return decrypted == null ? StringPool.EMPTY : decrypted;
	}

	private static boolean isCipherText(String encrypted) {
		return encrypted != null && encrypted.length() % 2 == 0 && CIPHER_PATTERN.matcher(encrypted).matches();
	}

	/**
	 * 使用SM2算法进行数据签名。
	 *
	 * @param input      需要签名的数据
	 * @param privateKey 私钥
	 * @return 签名
	 */
	public static byte[] sign(String input, String privateKey) {
		return sign(input, stringToPrivateKey(privateKey));
	}

	/**
	 * 使用SM2算法进行数据签名。
	 *
	 * @param input      需要签名的数据
	 * @param privateKey 私钥
	 * @return 签名
	 */
	public static byte[] sign(String input, ECPrivateKeyParameters privateKey) {
		try {
			SM2Signer signer = new SM2Signer();
			signer.init(true, new ParametersWithRandom(privateKey, new SecureRandom()));
			byte[] inputBytes = input.getBytes();
			signer.update(inputBytes, 0, inputBytes.length);
			return signer.generateSignature();
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * 使用SM2算法验证签名。
	 *
	 * @param input     数据
	 * @param signature 签名
	 * @param publicKey 公钥
	 * @return 是否验证成功
	 */
	public static boolean verify(String input, byte[] signature, String publicKey) {
		return verify(input, signature, stringToPublicKey(publicKey));
	}

	/**
	 * 使用SM2算法验证签名。
	 *
	 * @param input     数据
	 * @param signature 签名
	 * @param publicKey 公钥
	 * @return 是否验证成功
	 */
	public static boolean verify(String input, byte[] signature, ECPublicKeyParameters publicKey) {
		try {
			SM2Signer signer = new SM2Signer();
			signer.init(false, publicKey);
			byte[] inputBytes = input.getBytes();
			signer.update(inputBytes, 0, inputBytes.length);
			return signer.verifySignature(signature);
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * 获取公钥字符串。
	 *
	 * @param keyPair 密钥对
	 * @return 公钥字符串
	 */
	public static String getPublicKeyString(AsymmetricCipherKeyPair keyPair) {
		ECPublicKeyParameters ecPublicKeyParameters = (ECPublicKeyParameters) keyPair.getPublic();
		return Hex.toHexString(ecPublicKeyParameters.getQ().getEncoded(false));
	}

	/**
	 * 获取私钥字符串。
	 *
	 * @param keyPair 密钥对
	 * @return 私钥字符串
	 */
	public static String getPrivateKeyString(AsymmetricCipherKeyPair keyPair) {
		ECPrivateKeyParameters ecPrivateKeyParameters = (ECPrivateKeyParameters) keyPair.getPrivate();
		return Hex.toHexString(ecPrivateKeyParameters.getD().toByteArray());
	}

	/**
	 * 从字符串恢复公钥。
	 *
	 * @param data 公钥字符串
	 * @return 公钥
	 */
	public static ECPublicKeyParameters stringToPublicKey(String data) {
		return new ECPublicKeyParameters(DOMAIN_PARAMS.getCurve().decodePoint(Hex.decode(data)), DOMAIN_PARAMS);
	}

	/**
	 * 从字符串恢复私钥。
	 *
	 * @param data 私钥字符串
	 * @return 私钥
	 */
	public static ECPrivateKeyParameters stringToPrivateKey(String data) {
		// 私钥是无符号整数，最高位为 1 的标准 32 字节编码按有符号解析会得到负数
		return new ECPrivateKeyParameters(new BigInteger(1, Hex.decode(data)), DOMAIN_PARAMS);
	}

}
