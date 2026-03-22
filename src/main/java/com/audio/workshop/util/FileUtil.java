package com.audio.workshop.util;

import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 文件工具类
 */
@Component
public class FileUtil {
    
    /**
     * 判断文件是否为MP3格式
     * 通过读取文件头部的魔数（Magic Number）来判断
     * MP3文件头可能是：ID3v2标签（49 44 33）或直接是帧同步（FF FB/FF F3/FF F2）
     */
    public boolean isMp3File(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return false;
        }
        
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[3];
            int bytesRead = fis.read(header);
            
            if (bytesRead < 3) {
                return false;
            }
            
            // 检查ID3v2标签 (49 44 33 = "ID3")
            if (header[0] == 0x49 && header[1] == 0x44 && header[2] == 0x33) {
                return true;
            }
            
            // 检查MP3帧同步 (FF FB, FF F3, FF F2等)
            if (header[0] == (byte) 0xFF && (header[1] & 0xE0) == 0xE0) {
                return true;
            }
            
            // 检查文件扩展名（辅助判断）
            String fileName = file.getName().toLowerCase();
            return fileName.endsWith(".mp3");
            
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * 计算文件的MD5值
     */
    public String calculateMd5(File file) {
        try {
            // 获取MD5消息摘要实例
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 读取文件内容为字节数组
            byte[] fileBytes = FileUtils.readFileToByteArray(file);
            // 计算文件内容的MD5哈希值
            byte[] digest = md.digest(fileBytes);
            // 将字节数组转换为十六进制字符串
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                // 使用%02x格式化，确保每个字节都用两个十六进制字符表示
                sb.append(String.format("%02x", b));
            }
            // 返回MD5值的十六进制字符串表示
            return sb.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            // 捕获算法不存在或IO异常，转换为运行时异常抛出
            throw new RuntimeException("计算文件MD5失败", e);
        }
    }
    
    /**
     * 获取文件扩展名
     */
    public String getFileExtension(String fileName) {
        // 检查文件名是否为空或没有包含点号（ . ）
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        // 从点号后一位开始截取字符串，获取扩展名部分，toLowerCase() 将扩展名转换为小写，确保返回结果的一致性
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }
}
