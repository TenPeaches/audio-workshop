package com.audio.workshop.service;

import com.audio.workshop.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户注册
     */
    void register(String username, String password);
    
    /**
     * 用户登录
     */
    String login(String username, String password);
    
    /**
     * 根据ID查询用户
     */
    User getUserById(Long id);
    
    /**
     * 根据用户名查询用户
     */
    User getUserByUsername(String username);
}
