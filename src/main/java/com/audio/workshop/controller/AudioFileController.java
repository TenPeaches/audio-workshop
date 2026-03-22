package com.audio.workshop.controller;

import com.audio.workshop.common.PageResult;
import com.audio.workshop.common.Result;
import com.audio.workshop.common.ResultCode;
import com.audio.workshop.entity.AudioFile;
import com.audio.workshop.exception.BusinessException;
import com.audio.workshop.service.AudioFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/**
 * 音频文件控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/audio")
public class AudioFileController {
    
    @Autowired
    private AudioFileService audioFileService;
    
    /**
     * 上传音频文件
     */
    @PostMapping("/upload")
    @com.audio.workshop.annotation.RequireAuth
    public Result<Map<String, Object>> uploadAudioFile(
            @RequestParam("file") MultipartFile file,
            @RequestAttribute("userId") Long userId) {
        
        AudioFile audioFile = audioFileService.uploadAudioFile(userId, file);
        
        Map<String, Object> data = new HashMap<>();
        data.put("id", audioFile.getId());
        data.put("originalFileName", audioFile.getOriginalFileName());
        data.put("fileSize", audioFile.getFileSize());
        data.put("fileType", audioFile.getFileType());
        data.put("isMp3", audioFile.getIsMp3());
        data.put("message", audioFile.getIsMp3() ? "MP3文件上传成功" : "音频文件上传成功（非MP3格式）");
        
        return Result.success("文件上传成功", data);
    }
    
    /**
     * 获取当前用户的音频文件列表（分页）
     */
    @GetMapping("/list")
    @com.audio.workshop.annotation.RequireAuth
    public Result<PageResult<AudioFile>> getAudioFileList(
            @RequestAttribute("userId") Long userId, // 从请求头中获取用户ID
            @RequestParam(value = "page", defaultValue = "1") Integer page, // 分页参数码
            @RequestParam(value = "size", defaultValue = "10") Integer size) { // 每页显示数量
        // 调用服务层获取分页结果
        PageResult<AudioFile> pageResult = audioFileService.getAudioFilesByUserIdWithPage(userId, page, size);
        return Result.success(pageResult);
    }
    
    /**
     * 获取音频文件详情
     */
    @GetMapping("/{id}")
    @com.audio.workshop.annotation.RequireAuth
    public Result<AudioFile> getAudioFileDetail(@PathVariable Long id) {
        AudioFile audioFile = audioFileService.getAudioFileById(id);
        return Result.success(audioFile);
    }
    
    /**
     * 下载/播放音频文件
     */
    @GetMapping("/{id}/play")
    @com.audio.workshop.annotation.RequireAuth
    public ResponseEntity<Resource> playAudioFile(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        
        AudioFile audioFile = audioFileService.getAudioFileById(id);
        
        // 验证文件所有者
        if (!audioFile.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        File file = new File(audioFile.getFilePath());
        if (!file.exists()) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        
        Resource resource = new FileSystemResource(file);
        
        // 根据文件类型设置Content-Type
        String contentType = "audio/mpeg"; // 默认MP3
        String fileType = audioFile.getFileType().toLowerCase();
        switch (fileType) {
            case "mp3":
                contentType = "audio/mpeg";
                break;
            case "wav":
                contentType = "audio/wav";
                break;
            case "flac":
                contentType = "audio/flac";
                break;
            case "ogg":
                contentType = "audio/ogg";
                break;
            case "m4a":
                contentType = "audio/mp4";
                break;
            default:
                contentType = "audio/mpeg";
                break;
        }
        
        // 设置响应头
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(contentType));
        headers.setContentLength(file.length());
        
        // 设置文件名，支持中文
        try {
            String encodedFileName = URLEncoder.encode(audioFile.getOriginalFileName(), "UTF-8")
                    .replaceAll("\\+", "%20");
            headers.setContentDispositionFormData("inline", encodedFileName);
        } catch (UnsupportedEncodingException e) {
            headers.setContentDispositionFormData("inline", audioFile.getOriginalFileName());
        }
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }
    
    /**
     * 重命名音频文件
     */
    @PutMapping("/{id}/rename")
    @com.audio.workshop.annotation.RequireAuth
    public Result<AudioFile> renameAudioFile(
            @PathVariable Long id,
            @RequestParam("newFileName") String newFileName,
            @RequestAttribute("userId") Long userId) {
        
        AudioFile audioFile = audioFileService.renameAudioFile(id, userId, newFileName);
        return Result.success(audioFile);
    }
    
    /**
     * 删除音频文件
     */
    @DeleteMapping("/{id}")
    @com.audio.workshop.annotation.RequireAuth
    public Result<Map<String, Object>> deleteAudioFile(
            @PathVariable Long id,
            @RequestAttribute("userId") Long userId) {
        
        audioFileService.deleteAudioFile(id, userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("message", "文件删除成功");
        
        return Result.success("删除成功", data);
    }
}
