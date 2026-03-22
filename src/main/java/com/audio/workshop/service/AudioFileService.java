package com.audio.workshop.service;

import com.audio.workshop.entity.AudioFile;
import org.springframework.web.multipart.MultipartFile;
import com.audio.workshop.common.PageResult;

import java.util.List;

/**
 * 音频文件服务接口
 */
public interface AudioFileService {
    
    /**
     * 上传音频文件
     */
    AudioFile uploadAudioFile(Long userId, MultipartFile file);
    
    /**
     * 根据ID查询音频文件
     */
    AudioFile getAudioFileById(Long id);
    
    /**
     * 根据用户ID查询音频文件列表
     */
    List<AudioFile> getAudioFilesByUserId(Long userId);
    
    /**
     * 根据用户ID分页查询音频文件列表
     */
    PageResult<AudioFile> getAudioFilesByUserIdWithPage(Long userId, Integer page, Integer size);
    
    /**
     * 删除音频文件
     */
    void deleteAudioFile(Long id, Long userId);
    
    /**
     * 重命名音频文件
     */
    AudioFile renameAudioFile(Long id, Long userId, String newFileName);
}
