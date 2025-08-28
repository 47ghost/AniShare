package com.anishare.controller;


import com.anishare.dto.Result;
import com.anishare.util.AvatarAliyunOSS;
import com.anishare.util.ImageAliyunOSS;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;


@Slf4j
@RestController
public class UploadController {
    @Operation(summary = "上传头像")
    @PostMapping("/uploadavatar")
    public Result<String> upload(@RequestParam("file")  MultipartFile file) throws Exception {
        log.info("上传文件：{}", file);
        if (!file.isEmpty()) {
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extName = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString().replace("-", "") + extName;
            // 上传文件
            String url = AvatarAliyunOSS.upload(file.getBytes(), uniqueFileName);
            return Result.success(url);
        }
        return new Result<String>(-1, "上传失败", null);
    }


    @Operation(summary = "上传图片")
    @PostMapping("/uploadimage")
    public Result<String> uploadImage(@RequestParam("file")  MultipartFile file) throws Exception {

        if (file.isEmpty()) {
            return new Result<>(-1, "上传失败，文件为空", null);
        }

        // 上传文件到阿里云OSS
        String url = ImageAliyunOSS.upload(file.getBytes(), file.getOriginalFilename());

        log.info("图片上传成功，URL：{}", url);
        return Result.success(url);
    }



}
