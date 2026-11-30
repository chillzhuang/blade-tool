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
package org.springblade.core.api.crypto.mvc;

import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springblade.core.api.crypto.exception.ApiCryptoException;
import org.springblade.core.api.crypto.props.ApiCryptoProperties;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.api.ResultCode;

/**
 * 报文加密异常翻译，密文不可用属客户端错误，先于全局兜底翻译器按 400 返回
 *
 * @author BladeX
 */
@Slf4j
@AutoConfiguration
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(value = ApiCryptoProperties.PREFIX + ".enabled", havingValue = "true", matchIfMissing = true)
public class ApiCryptoExceptionTranslator {

	@ExceptionHandler(ApiCryptoException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public R<Object> handleError(ApiCryptoException e) {
		log.warn("报文加密异常: {}", e.getMessage());
		return R.fail(ResultCode.FAILURE, e.getMessage());
	}

}
