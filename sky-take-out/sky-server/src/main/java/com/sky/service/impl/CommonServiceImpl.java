package com.sky.service.impl;

import com.sky.service.CommonService;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@Service
@Slf4j
public class CommonServiceImpl implements CommonService {
    @Autowired
    private AliOssUtil aliOssUtil;

    /**
     * 文件上传
     * 总的功能就是重新构造文件名，让uid唯一，不会出现重名
     * @param file
     * @return
     */
    public String upload(MultipartFile file){
        String filePath = null;
        // 原始文件名
        String originalFilename = file.getOriginalFilename();
        // 构造新文件名
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        // 添加UUID
        String objectName = UUID.randomUUID().toString() + extension;
        try{
             filePath = aliOssUtil.upload(file.getBytes(),objectName);
        }catch (Exception e){
            log.error("文件上传失败：{}",e);
        }
        return filePath;
    }
}
