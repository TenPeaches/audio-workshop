package com.audio.workshop.controller;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

/**
 * 用户控制器测试
 */
public class UserControllerTest extends BaseTest {

    /**
     * 测试用户注册
     */
    @Test
    public void testRegister() {
        // 使用基于时间戳的唯一用户名，避免冲突
        String uniqueUsername = "testuser" + System.currentTimeMillis();
        
        given()
            .contentType(ContentType.URLENC)
            .formParam("username", uniqueUsername)
            .formParam("password", "123456")
            .formParam("captchaId", "test")
            .formParam("captchaCode", "1234")
        .when()
            .post("/api/user/register")
        .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("message", org.hamcrest.Matchers.equalTo("注册成功"));
        
        // 清理创建的测试用户
        deleteUser(uniqueUsername);
    }

    /**
     * 测试用户登录
     */
    @Test
    public void testLogin() {
        given()
            .contentType(ContentType.URLENC)
            .formParam("username", testUsername)
            .formParam("password", "123456")
            .formParam("captchaId", "test")
            .formParam("captchaCode", "1234")
        .when()
            .post("/api/user/login")
        .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("message", org.hamcrest.Matchers.equalTo("登录成功"))
            .body("data.token", org.hamcrest.Matchers.notNullValue());
    }

    /**
     * 测试获取用户信息
     */
    @Test
    public void testGetUserInfo() {
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + token)
        .when()
            .get("/api/user/info")
        .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("data.username", org.hamcrest.Matchers.equalTo(testUsername));
    }
}