package com.zb.kl.controller;


import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.service.UploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * @date 2024/9/11 15:48
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@RequiredArgsConstructor
@Slf4j
@RestController
public class UploadController {
    private final UploadService uploadService;

    @PostMapping("/upload")
    public Response<Map<String,Object>> upload(@RequestParam("file") MultipartFile multipartFile) {
        log.info("Upload start...");

        try {
            Map<String, Object> result = uploadService.upload(multipartFile);

            log.info("Upload completed [result={}].", result);

            return Response.success(result);
        } catch (Exception e) {
            log.error("Upload error", e);

            return Response.failure();
        }
    }

    @GetMapping("/download")
    public Response<String> download(@RequestParam("minFileName") String minFileName) {
        log.info("Download start...");

        try {
            String result = uploadService.download(minFileName);

            log.info("Download download [result={}].", result);

            return Response.success(result);
        } catch (Exception e) {
            log.error("Download error", e);

            return Response.failure();
        }
    }

    @GetMapping("/delete")
    public Response<Void> delete(@RequestParam("minFileName") String minFileName) {
        log.info("Delete start...");

        try {
            uploadService.delete(minFileName);

            log.info("Delete completed.");

            return Response.success();
        } catch (Exception e) {
            log.error("Delete error", e);

            return Response.failure();
        }
    }

}
