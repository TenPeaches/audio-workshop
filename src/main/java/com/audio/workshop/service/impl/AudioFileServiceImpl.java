package com.audio.workshop.service.impl;

import com.audio.workshop.common.PageResult;
import com.audio.workshop.common.ResultCode;
import com.audio.workshop.entity.AudioFile;
import com.audio.workshop.exception.BusinessException;
import com.audio.workshop.mapper.AudioFileMapper;
import com.audio.workshop.service.AudioFileService;
import com.audio.workshop.util.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * 音频文件服务实现类
 */
@Slf4j
@Service
public class AudioFileServiceImpl implements AudioFileService {
    
    @Autowired
    private AudioFileMapper audioFileMapper;
    
    @Autowired
    private FileUtil fileUtil;
    
    @Value("${audio.workshop.upload-path}")
    private String uploadPath;
    
    @Override
    @Transactional(rollbackFor = Exception.class) // 开启事务，确保文件上传操作的原子性
    public AudioFile uploadAudioFile(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }
        
        // 创建上传目录
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 生成存储文件名
        String originalFileName = file.getOriginalFilename(); // 获取原始文件名
        String fileExtension = fileUtil.getFileExtension(originalFileName); // 获取文件扩展名
        String storedFileName = UUID.randomUUID().toString() + "." + fileExtension; // 生成存储文件名，确保唯一性
        // 构建完整的文件路径，File.separator 在Windows下为 \，在Linux下为 /，确保路径分隔符的一致性
        String filePath = uploadPath + File.separator + storedFileName;
        
        // 保存文件
        try {
            // transferTo方法会自动创建必要的目录结构，如果目标目录不存在,然后将文件内容写入到目标文件中
            file.transferTo(new File(filePath));
            log.info("文件保存成功: {}, 大小: {}", filePath, file.getSize());
        } catch (IOException e) {
            log.error("文件保存失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }
        
        // 读取文件并检测是否为MP3格式
        File savedFile = new File(filePath);
        boolean isMp3 = fileUtil.isMp3File(savedFile);
        
        // 计算文件MD5
        String fileMd5 = fileUtil.calculateMd5(savedFile);
        
        // 检查当前用户是否已上传过该文件（按用户+MD5去重）
        AudioFile existUserFile = audioFileMapper.selectByUserIdAndMd5(userId, fileMd5);
        if (existUserFile != null) {
            // 如果当前用户已上传过该文件，删除刚上传的文件，返回已存在的文件信息
            savedFile.delete();
            log.info("用户 {} 重复上传文件，MD5: {}", userId, fileMd5);
            return existUserFile;
        }
        
        // 检查是否有其他用户上传过相同文件（通过MD5）
        AudioFile existFile = audioFileMapper.selectByMd5(fileMd5);
        
        // 创建音频文件记录
        AudioFile audioFile = new AudioFile();
        audioFile.setUserId(userId);
        audioFile.setOriginalFileName(originalFileName);
        audioFile.setFileType(fileExtension.toUpperCase());
        audioFile.setIsMp3(isMp3);
        audioFile.setFileMd5(fileMd5);
        
        if (existFile != null) {
            // 如果存在相同文件，复用已存在的文件信息
            audioFile.setStoredFileName(existFile.getStoredFileName());
            audioFile.setFilePath(existFile.getFilePath());
            audioFile.setFileSize(existFile.getFileSize());
            // 删除刚上传的文件
            savedFile.delete();
            log.info("用户 {} 上传文件，复用已存在的物理文件，MD5: {}", userId, fileMd5);
        } else {
            // 如果不存在相同文件，使用新文件信息
            audioFile.setStoredFileName(storedFileName);
            audioFile.setFilePath(filePath);
            audioFile.setFileSize(savedFile.length());
            log.info("音频文件上传成功: {}, 是否为MP3: {}", originalFileName, isMp3);
        }
        
        // 插入数据库记录
        audioFileMapper.insert(audioFile);
        
        return audioFile;
    }
    
    @Override
    public AudioFile getAudioFileById(Long id) {
        AudioFile audioFile = audioFileMapper.selectById(id);
        if (audioFile == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        return audioFile;
    }
    
    @Override
    public List<AudioFile> getAudioFilesByUserId(Long userId) {
        return audioFileMapper.selectByUserId(userId);
    }
    
    @Override
    public PageResult<AudioFile> getAudioFilesByUserIdWithPage(Long userId, Integer page, Integer size) {
        // 参数校验
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100; // 限制每页最大100条
        }
        
        // 计算偏移量
        Integer offset = (page - 1) * size;
        
        // 查询总数
        Long total = audioFileMapper.countByUserId(userId);
        
        // 查询分页数据
        List<AudioFile> list = audioFileMapper.selectByUserIdWithPage(userId, offset, size);
        
        return new PageResult<>(list, total, page, size);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAudioFile(Long id, Long userId) {
        AudioFile audioFile = audioFileMapper.selectById(id);
        if (audioFile == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        
        // 验证文件所有者
        if (!audioFile.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        // 检查文件MD5使用次数，只有当使用次数≤1时才删除物理文件
        int count = audioFileMapper.countByMd5(audioFile.getFileMd5());
        if (count <= 1) {
            // 删除物理文件
            File file = new File(audioFile.getFilePath());
            if (file.exists()) {
                file.delete();
                log.info("物理文件删除成功: {}", audioFile.getFilePath());
            }
        } else {
            log.info("文件MD5被多个用户使用，仅删除数据库记录，保留物理文件: {}", audioFile.getFileMd5());
        }
        
        // 删除数据库记录
        audioFileMapper.deleteById(id);
        log.info("音频文件删除成功: {}", id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AudioFile renameAudioFile(Long id, Long userId, String newFileName) {
        AudioFile audioFile = audioFileMapper.selectById(id);
        if (audioFile == null) {
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        
        // 验证文件所有者
        if (!audioFile.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        // 验证新文件名
        if (newFileName == null || newFileName.trim().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "文件名不能为空");
        }
        
        // 保留原文件扩展名
        String fileExtension = fileUtil.getFileExtension(audioFile.getOriginalFileName());
        String finalFileName = newFileName.trim();
        // 确保新文件名包含扩展名
        if (!finalFileName.toLowerCase().endsWith("." + fileExtension.toLowerCase())) {
            finalFileName = finalFileName + "." + fileExtension;
        }
        
        // 更新文件名
        audioFile.setOriginalFileName(finalFileName);
        audioFileMapper.update(audioFile);
        
        log.info("音频文件重命名成功: {} -> {}", audioFile.getId(), finalFileName);
        return audioFile;
    }
}
