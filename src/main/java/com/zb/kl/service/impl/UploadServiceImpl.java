package com.zb.kl.service.impl;

import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.dto.MinIoUploadResDTO;
import com.zb.kl.service.UploadService;
import com.zb.kl.util.MinioComponent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @date 2024/9/12 14:58
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
@Service
public class UploadServiceImpl implements UploadService {
    @Resource
    private MinioComponent minioComponent;

    @Value("${minio.multimediaBucketName}")
    private String bucketName;

    @Override
    public Map<String, Object> upload(MultipartFile multipartFile) throws Exception {
        if (multipartFile.isEmpty()) {
            log.error("MultipartFile cannot be blank.");

            throw CommonException.error("MultipartFile cannot be blank.");
        }

        MinIoUploadResDTO uploadResDTO = minioComponent.upload(multipartFile, bucketName, "");

        Map<String, Object> result = Maps.newHashMap();
        result.put("fileName", multipartFile.getOriginalFilename());
        result.put("minFileName", uploadResDTO.getMinFileName());
        result.put("minFileUrl", uploadResDTO.getMinFileUrl());

        return result;
    }

    @Override
    public String download(String minFileName) {
        return minioComponent.getObjectUrl(bucketName, minFileName, 7);
    }

    @Override
    public void delete(String minFileName) {
        minioComponent.removeObject(bucketName, minFileName);
    }

}
