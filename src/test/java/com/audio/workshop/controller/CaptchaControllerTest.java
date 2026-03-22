package com.audio.workshop.controller;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

/**
 * 验证码控制器测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CaptchaControllerTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setup() {
        RestAssured.port = port;
    }

    /**
     * 测试生成验证码
     */
    @Test
    public void testGenerateCaptcha() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/captcha/generate")
        .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("data.captchaId", notNullValue())
            .body("data.imageBase64", notNullValue());
    }
}