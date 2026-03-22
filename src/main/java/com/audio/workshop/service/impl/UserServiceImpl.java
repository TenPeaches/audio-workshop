package com.audio.workshop.service.impl;

import com.audio.workshop.common.ResultCode;
import com.audio.workshop.entity.User;
import com.audio.workshop.exception.BusinessException;
import com.audio.workshop.mapper.UserMapper;
import com.audio.workshop.service.UserService;
import com.audio.workshop.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper; // 数据访问层，用于数据库操作
    
    @Autowired
    private BCryptPasswordEncoder passwordEncoder; // 密码加密器，用于存储和验证密码
    
    @Autowired
    private JwtUtil jwtUtil; // JWT Token生成工具
    
    @Override
    /**
     * 事务注解：标记该方法需要在事务中执行，确保操作的原子性
     * rollbackFor = Exception.class：当方法抛出任何Exception类型的异常时，事务会回滚
     * 确保在用户注册过程中，如果任何步骤失败（如用户名已存在、密码加密失败等），
     * 数据库操作会被完全回滚，保持数据一致性
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(String username, String password) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(username);
        if (existUser != null) {
            throw new BusinessException(ResultCode.USERNAME_EXISTS);
        }
        
        // 使用BCrypt对密码进行加密
        String encodedPassword = passwordEncoder.encode(password);
        
        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(encodedPassword);
        
        userMapper.insert(user);
        log.info("用户注册成功: {}", username);
    }
    
    @Override
    public String login(String username, String password) {
        // 查询用户
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }
        
        // 验证密码（BCrypt会自动处理加密比较）
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }
        
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        log.info("用户登录成功: {}", username);
        return token;
    }
    
    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    
    @Override
    public User getUserByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
}
