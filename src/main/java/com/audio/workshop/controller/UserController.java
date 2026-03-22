package com.audio.workshop.controller;

import com.audio.workshop.common.Result;
import com.audio.workshop.common.ResultCode;
import com.audio.workshop.entity.User;
import com.audio.workshop.exception.BusinessException;
import com.audio.workshop.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 */
@Slf4j
@RestController // 标识为RESTful控制器，处理HTTP请求，自动将返回值转换为JSON格式
@RequestMapping("/api/user") // 映射路径为 /api/user
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private CaptchaController captchaController;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Map<String, Object>> register(
        /**
         * @RequestParam ：获取URL参数
         * @NotBlank ：验证参数不能为空为空
         * @Size ：验证参数长度在指定范围内
         * 当用户名为空时，会触发 ConstraintViolationException 异常
         * GlobalExceptionHandler 中的 handleConstraintViolationException 方法会捕获该异常
         * 会提取 @NotBlank 中定义的 message 信息
         */
            @RequestParam @NotBlank(message = "用户名不能为空") String username,
            @RequestParam @NotBlank(message = "密码不能为空") 
            @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间") String password,
            @RequestParam @NotBlank(message = "验证码ID不能为空") String captchaId,
            @RequestParam @NotBlank(message = "验证码不能为空") String captchaCode) {
        
        // 验证验证码
        if (!captchaController.verifyCaptcha(captchaId, captchaCode)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "验证码错误或已过期");
        }
        
        userService.register(username, password);
        
        Map<String, Object> data = new HashMap<>();
        data.put("username", username);
        data.put("message", "注册成功");
        
        return Result.success("注册成功", data);
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(
            @RequestParam @NotBlank(message = "用户名不能为空") String username,
            @RequestParam @NotBlank(message = "密码不能为空") String password,
            @RequestParam @NotBlank(message = "验证码ID不能为空") String captchaId,
            @RequestParam @NotBlank(message = "验证码不能为空") String captchaCode) {
        
        // 验证验证码
        if (!captchaController.verifyCaptcha(captchaId, captchaCode)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "验证码错误或已过期");
        }
        
        String token = userService.login(username, password);
        
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", username);
        
        return Result.success("登录成功", data);
    }
    
    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    @com.audio.workshop.annotation.RequireAuth // 标记需要登录才能访问的接口
    public Result<Map<String, Object>> getUserInfo(@RequestAttribute("userId") Long userId) { // userId 是拦截器存入的请求属性
        User user = userService.getUserById(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        
        return Result.success(data);
    }
}
