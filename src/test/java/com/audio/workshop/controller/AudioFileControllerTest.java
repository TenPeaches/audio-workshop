package com.audio.workshop.controller;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * 音频文件控制器测试
 */
public class AudioFileControllerTest extends BaseTest {

    private Integer audioFileId;

    @BeforeEach
    public void setUp() {
        super.setUp();
        
        // 创建uploads目录
        File uploadsDir = new File("D:/code/audio-workshop/uploads");
        if (!uploadsDir.exists()) {
            uploadsDir.mkdirs();
        }
        
        // 创建临时测试MP3文件（添加基本的MP3头信息）
        File tempFile = new File(uploadsDir, "test.mp3");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            // 写入ID3v2标签头
            fos.write(new byte[]{0x49, 0x44, 0x33, 0x03, 0x00, 0x00, 0x00, 0x00, 0x00, 0x0a});
            // 写入一些基本数据
            fos.write(new byte[]{0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00});
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 测试上传音频文件
     */
    @Test
    public void testUploadAudioFile() {
        // 创建一个临时的测试MP3文件
        File testFile = new File("test.mp3");
        try {
            // 写入ID3v2标签头
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(testFile)) {
                fos.write(new byte[]{0x49, 0x44, 0x33, 0x03, 0x00, 0x00, 0x00, 0x00, 0x00, 0x0a});
                // 写入一些基本数据
                fos.write(new byte[]{0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00});
            }
        } catch (java.io.IOException e) {
            e.printStackTrace();
        }

        audioFileId = given()
            .header("Authorization", "Bearer " + token)
            .multiPart("file", testFile, "audio/mpeg")
            .when()
            .post("/api/audio/upload")
            .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("data.id", org.hamcrest.Matchers.notNullValue())
            .extract()
            .path("data.id");

        System.out.println("Uploaded audio file id: " + audioFileId);
        
        // 清理临时文件
        testFile.delete();
    }

    /**
     * 测试获取音频文件列表
     */
    @Test
    public void testGetAudioFileList() {
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + token)
            .queryParam("page", 1)
            .queryParam("size", 10)
        .when()
            .get("/api/audio/list")
        .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("data.list", org.hamcrest.Matchers.notNullValue());
    }

    /**
     * 测试获取音频文件详情
     */
    @Test
    public void testGetAudioFileDetail() {
        // 先上传一个文件
        testUploadAudioFile();

        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + token)
        .when()
            .get("/api/audio/" + audioFileId)
        .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("data.id", org.hamcrest.Matchers.equalTo(audioFileId));
    }

    /**
     * 测试播放音频文件
     */
    @Test
    public void testPlayAudioFile() {
        // 先上传一个文件
        testUploadAudioFile();

        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + token)
        .when()
            .get("/api/audio/" + audioFileId + "/play")
        .then()
            .statusCode(200);
    }

    /**
     * 测试重命名音频文件
     */
    @Test
    public void testRenameAudioFile() {
        // 先上传一个文件
        testUploadAudioFile();

        String newFileName = "test_renamed";

        given()
            .contentType(ContentType.URLENC)
            .header("Authorization", "Bearer " + token)
            .formParam("newFileName", newFileName)
        .when()
            .put("/api/audio/" + audioFileId + "/rename")
        .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("data.originalFileName", org.hamcrest.Matchers.containsString(newFileName));
    }

    /**
     * 测试删除音频文件
     */
    @Test
    public void testDeleteAudioFile() {
        // 先上传一个文件
        testUploadAudioFile();

        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + token)
        .when()
            .delete("/api/audio/" + audioFileId)
        .then()
            .statusCode(200)
            .body("code", org.hamcrest.Matchers.equalTo(200))
            .body("message", org.hamcrest.Matchers.equalTo("删除成功"));
    }
}