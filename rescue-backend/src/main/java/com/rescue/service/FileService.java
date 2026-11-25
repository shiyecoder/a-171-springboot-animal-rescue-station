package com.rescue.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件服务接口
 * 提供文件上传功能，支持图片格式校验和大小限制
 *
 * @author rescue
 */
public interface FileService {

    /**
     * 上传文件
     *
     * @param file 上传的文件
     * @return 文件访问路径
     */
    String upload(MultipartFile file);
}
