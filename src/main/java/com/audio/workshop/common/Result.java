package com.audio.workshop.common;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一响应结果封装类
 * 用于封装所有接口的响应结果，确保返回格式一致
 * 使用泛型T来支持不同类型的数据返回
 * @param <T> 响应数据的类型，可以是任意Java类型
 */
@Data
public class Result<T> implements Serializable {
    /**
     * 序列化版本号，用于序列化和反序列化时的版本控制
     */
    private static final long serialVersionUID = 1L;
    
    /**
     * 响应状态码
     * 200表示成功，500表示服务器内部错误，其他自定义状态码
     */
    private Integer code;
    
    /**
     * 响应消息
     * 描述响应的结果，如"操作成功"、"用户名已存在"等
     */
    private String message;
    
    /**
     * 响应数据
     * 泛型T表示可以返回任意类型的数据
     * 例如：用户信息、列表数据、token等          
     */     
    private T data;
    
    /**
     * 响应时间戳
     * 记录响应的时间，单位为毫秒
     */
    private Long timestamp;
    
    /**
     * 默认构造方法
     * 初始化时间戳为当前系统时间
     */
    public Result() {
        this.timestamp = System.currentTimeMillis();
    }
    
    /**
     * 带参构造方法
     * 初始化响应状态码、消息、数据和时间戳       
     * @param code 响应状态码
     * @param message 响应消息
     * @param data 响应数据
     */
    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }
    
    /**
     * 成功响应静态方法
     * 用于快速创建成功响应对象，状态码默认为200
     * @param <T> 响应数据的类型
     * @param data 响应数据
     * @return 成功的响应对象
     * 说明：这里的两个T分别有不同作用：
     * 1. 方法名前的<T>：是泛型方法的声明，告诉编译器这是一个泛型方法，T是类型参数
     * 2. Result<T>中的T：是返回类型的一部分，表示返回的是一个Result类型的对象，其中T是具体的数据类型
     * 3. 方法参数中的T：表示data参数的类型，与返回类型中的T保持一致
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }
    
    /**
     * 带消息的成功响应静态方法
     * @param <T> 响应数据的类型
     * 用于快速创建带自定义消息的成功响应对象，状态码默认为200
     * @param message 自定义成功消息
     * @param data 响应数据
     * @return 带自定义消息的成功响应对象
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }
    
    /**
     * 失败响应静态方法
     * 用于快速创建失败响应对象，状态码默认为500
     * @param <T> 响应数据的类型
     * @param message 失败消息
     * @return 失败的响应对象
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }
    
    /**
     * 带状态码的失败响应静态方法
     * 用于快速创建带自定义状态码的失败响应对象
     * @param <T> 响应数据的类型
     * @param code 自定义失败状态码
     * @param message 失败消息
     * @return 带自定义状态码的失败响应对象
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
