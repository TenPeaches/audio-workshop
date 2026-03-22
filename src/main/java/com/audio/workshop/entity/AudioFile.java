package com.audio.workshop.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 音频文件实体类
 */
@Data
public class AudioFile {
    /**
     * 文件ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 原始文件名
     */
    private String originalFileName;
    
    /**
     * 存储文件名
     */
    private String storedFileName;
    
    /**
     * 文件路径
     */
    private String filePath;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize; 
    
    /**
     * 文件类型（如：MP3）
     */
    private String fileType;
    
    /**
     * 是否为MP3格式
     */
    private Boolean isMp3;
    
    /**
     * 文件MD5值
     */
    private String fileMd5; //用于校验文件完整性和避免重复上传
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
