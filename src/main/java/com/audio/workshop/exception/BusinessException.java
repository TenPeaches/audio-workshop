package com.audio.workshop.exception;

import com.audio.workshop.common.ResultCode;
import lombok.Getter;

/**
 * 业务异常类
 * 继承 RuntimeException 类，用于表示运行时的业务逻辑错误
 */
@Getter // 提供getter方法，用于获取异常码和消息
public class BusinessException extends RuntimeException {
    /**
     * 错误状态码
     * 对应HTTP状态码或自定义业务状态码
     */
    private final Integer code;
    
    /**
     * 构造方法：仅传入错误消息
     * 状态码默认为500（服务器内部错误）
     * @param message 错误消息
     */
    public BusinessException(String message) {
        super(message); 
        this.code = 500;
    }
    
    /**
     * 构造方法：传入状态码和错误消息
     * @param code 错误状态码
     * @param message 错误消息
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
    
    /**
     * 构造方法：传入ResultCode枚举
     * 自动获取枚举中的状态码和消息
     * @param resultCode ResultCode枚举对象
     */
    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
}
