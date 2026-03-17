package com.petplatform.utils;

import com.petplatform.common.exception.BusinessException;
import com.petplatform.common.result.ResultCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传工具类
 */
@Component
public class FileUtils {

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @Value("${upload.allowed-types:jpg,jpeg,png,gif,bmp,webp}")
    private String allowedTypes;

    @Value("${upload.max-size:10485760}")
    private Long maxSize;

    /**
     * 上传单个文件
     *
     * @param file 文件
     * @return 访问URL路径
     */
    public String upload(MultipartFile file) {
        // 校验文件
        validateFile(file);

        // 按日期生成子目录
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String dirPath = uploadPath + File.separator + datePath;
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;

        // 保存文件
        File destFile = new File(dir, newFilename);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }

        return "/uploads/" + datePath + "/" + newFilename;
    }

    /**
     * 批量上传文件
     *
     * @param files 文件数组
     * @return URL路径列表
     */
    public List<String> uploadBatch(MultipartFile[] files) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            urls.add(upload(file));
        }
        return urls;
    }

    /**
     * 校验文件类型和大小
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }
        // 校验文件大小
        if (file.getSize() > maxSize) {
            throw new BusinessException(ResultCode.FILE_SIZE_ERROR);
        }
        // 校验文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new BusinessException(ResultCode.FILE_TYPE_ERROR);
        }
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        List<String> allowed = Arrays.asList(allowedTypes.split(","));
        if (!allowed.contains(extension)) {
            throw new BusinessException(ResultCode.FILE_TYPE_ERROR);
        }
    }
}
