package com.audio.workshop.mapper;

import com.audio.workshop.entity.AudioFile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 音频文件Mapper接口
 */
@Mapper
public interface AudioFileMapper {
    
    /**
     * 根据ID查询音频文件
     */
    AudioFile selectById(@Param("id") Long id);
    
    /**
     * 根据用户ID查询音频文件列表
     */
    List<AudioFile> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID分页查询音频文件列表
     */
    List<AudioFile> selectByUserIdWithPage(@Param("userId") Long userId, 
                                           @Param("offset") Integer offset, 
                                           @Param("limit") Integer limit);
    
    /**
     * 根据用户ID统计音频文件总数
     */
    Long countByUserId(@Param("userId") Long userId);
    
    /**
     * 根据MD5查询音频文件
     */
    AudioFile selectByMd5(@Param("md5") String md5);
    
    /**
     * 根据用户ID和MD5查询音频文件（用于检查用户是否已上传过该文件）
     */
    AudioFile selectByUserIdAndMd5(@Param("userId") Long userId, @Param("md5") String md5);
    
    /**
     * 根据MD5统计音频文件数量（用于检查是否有其他用户也在使用该文件）
     */
    int countByMd5(@Param("md5") String md5);
    
    /**
     * 插入音频文件
     */
    int insert(AudioFile audioFile);
    
    /**
     * 更新音频文件
     */
    int update(AudioFile audioFile);
    
    /**
     * 删除音频文件
     */
    int deleteById(@Param("id") Long id);
}
