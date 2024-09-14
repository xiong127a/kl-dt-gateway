package com.zb.kl.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * @date 2024/9/12 14:58
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface UploadService {
    Map<String,Object> upload(MultipartFile multipartFile) throws Exception;

    String download(String minFileName);

    void delete(String minFileName);
}
