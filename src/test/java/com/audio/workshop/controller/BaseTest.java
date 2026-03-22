package com.audio.workshop.controller;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.util.List;

import static org.hamcrest.Matchers.equalTo;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BaseTest {
    
    @LocalServerPort
    protected int port;
    
    protected String token;
    protected String testUsername;
    
    @BeforeEach
    public void setUp() {
        RestAssured.port = port;
        
        testUsername = "testuser" + System.currentTimeMillis();
        
        // 注册用户
        given()
            .contentType(ContentType.URLENC)
            .formParam("username", testUsername)
            .formParam("password", "123456")
            .formParam("captchaId", "test")
            .formParam("captchaCode", "1234")
            .when()
            .post("/api/user/register")
            .then()
            .statusCode(200)
            .body("code", equalTo(200));
        
        // 登录获取token
        Response response = given()
            .contentType(ContentType.URLENC)
            .formParam("username", testUsername)
            .formParam("password", "123456")
            .formParam("captchaId", "test")
            .formParam("captchaCode", "1234")
            .when()
            .post("/api/user/login")
            .then()
            .statusCode(200)
            .body("code", equalTo(200))
            .extract()
            .response();
        
        token = response.jsonPath().getString("data.token");
    }
    
    @AfterEach
    public void tearDown() {
        try {
            // 删除测试用户的音频文件
            Response listResponse = given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/audio/list")
                .then()
                .statusCode(200)
                .extract()
                .response();
            
            List<Object> fileIds = listResponse.jsonPath().getList("data.list.id");
            for (Object fileIdObj : fileIds) {
                Long fileId = Long.valueOf(fileIdObj.toString());
                given()
                    .header("Authorization", "Bearer " + token)
                    .when()
                    .delete("/api/audio/" + fileId)
                    .then()
                    .statusCode(200);
            }
            
            // 删除测试用户
            deleteUser(testUsername);
        } catch (Exception e) {
            // 清理失败不影响测试结果
        }
    }
    
    @AfterAll
    public static void cleanUpAll() {
        try {
            // 全局清理所有测试用户
            Class.forName("com.mysql.cj.jdbc.Driver");
            java.sql.Connection conn = java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/audio_workshop", "root", "1234"
            );
            java.sql.Statement stmt = conn.createStatement();
            stmt.executeUpdate("DELETE FROM user WHERE username LIKE 'testuser%'");
            stmt.close();
            conn.close();
        } catch (Exception e) {
            // 忽略异常
        }
    }
    
    /**
     * 删除指定用户名的用户
     */
    protected void deleteUser(String username) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            java.sql.Connection conn = java.sql.DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/audio_workshop", "root", "1234"
            );
            java.sql.PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM user WHERE username = ?"
            );
            stmt.setString(1, username);
            stmt.executeUpdate();
            stmt.close();
            conn.close();
        } catch (Exception e) {
            // 忽略异常
        }
    }
    
    /**
     * 简化RestAssured调用
     */
    protected RequestSpecification given() {
        return RestAssured.given();
    }
}