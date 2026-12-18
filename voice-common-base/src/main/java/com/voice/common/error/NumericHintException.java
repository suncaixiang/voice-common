package com.voice.common.error;

import java.util.Map;

/**
 * 携带可公开数字提示的业务异常，仅将显式指定的字段写入响应。
 *
 * @author scx
 */
public abstract class NumericHintException extends BizException {
    /** 错误文案和 HTTP 状态沿用统一错误码。 */
    protected NumericHintException(ErrorCode code) {
        super(code);
    }

    /** 子类明确列出允许客户端读取的提示数值。 */
    public abstract Map<String, Integer> hint();
}
