package com.audio.workshop.common;

/**
 * 响应状态码枚举
 */
public enum ResultCode {
    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),
    
    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),
    
    /**
     * 未授权
     */
    UNAUTHORIZED(401, "未授权，请先登录"),
    
    /**
     * 禁止访问
     */
    FORBIDDEN(403, "禁止访问"),
    
    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),
    
    /**
     * 服务器错误
     */
    SERVER_ERROR(500, "服务器内部错误"),
    
    /**
     * 用户名已存在
     */
    USERNAME_EXISTS(1001, "用户名已存在"),
    
    /**
     * 用户名或密码错误
     */
    LOGIN_ERROR(1002, "用户名或密码错误"),
    
    /**
     * Token无效或过期
     */
    TOKEN_INVALID(1003, "Token无效或已过期"),
    
    /**
     * 文件格式不支持
     */
    FILE_TYPE_ERROR(2001, "文件格式不支持"),
    
    /**
     * 文件上传失败
     */
    FILE_UPLOAD_ERROR(2002, "文件上传失败"),
    
    /**
     * 文件不存在
     */
    FILE_NOT_FOUND(2003, "文件不存在");
    
    private final Integer code;
    private final String message;
    
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public Integer getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
}
