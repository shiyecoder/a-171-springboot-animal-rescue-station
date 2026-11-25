package com.rescue.service.impl;

import com.rescue.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件服务实现类
 * 实现文件上传功能，支持图片格式校验和大小限制
 * 文件保存到本地磁盘，返回可访问的相对路径
 *
 * @author rescue
 */
@Service
public class FileServiceImpl implements FileService {

    /** 文件上传路径，通过配置文件注入 */
    @Value("${file.upload-path:./uploads/}")
    private String uploadPath;

    /** 允许上传的文件类型 */
    private static final List<String> ALLOWED_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif");

    /** 最大文件大小（5MB） */
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    /**
     * 上传文件
     * 1. 校验文件是否为空
     * 2. 校验文件类型（仅允许jpg、jpeg、png、gif）
     * 3. 校验文件大小（不超过5MB）
     * 4. 生成UUID重命名文件，避免文件名冲突
     * 5. 保存到指定目录
     * 6. 返回可访问的相对路径
     *
     * @param file 上传的文件
     * @return 文件访问路径
     */
    @Override
    public String upload(MultipartFile file) {
        // 校验文件是否为空
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        // 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new RuntimeException("文件名不能为空");
        }

        // 获取文件后缀名
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();

        // 校验文件类型
        if (!ALLOWED_TYPES.contains(suffix)) {
            throw new RuntimeException("不支持的文件类型，仅允许上传: " + String.join(", ", ALLOWED_TYPES));
        }

        // 校验文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("文件大小不能超过5MB");
        }

        // 创建上传目录（如果不存在）
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                throw new RuntimeException("创建上传目录失败");
            }
        }

        // 使用UUID重命名文件，避免文件名重复
        String newFilename = UUID.randomUUID().toString().replace("-", "") + "." + suffix;

        // 保存文件到指定目录
        File destFile = new File(uploadPath + newFilename);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new RuntimeException("文件上传失败: " + e.getMessage());
        }

        // 返回文件名，前端通过 /api/file/ + 文件名 访问
        return newFilename;
    }
}
