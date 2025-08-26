package com.anishare.controller;


import com.anishare.dto.Result;
import com.anishare.dto.images.AddImageRequest;
import com.anishare.entity.ImageEntity;
import com.anishare.entity.User;
import com.anishare.service.ImageService;
import com.anishare.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/images")
public class ImageController {


    @Autowired
    private UserService userService;

    @Autowired
    private ImageService imageService;


    @Operation(summary = "添加新图片")
    @PostMapping
    public Result<Void> addImage(@RequestBody AddImageRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        User uploader = userService.findByUsername(userDetails.getUsername());
        imageService.addImage(request, uploader);
        log.info("用户{}添加了新图片", uploader.getUsername());
        return Result.success();
    }


    @Operation(summary = "查询所有图片,不包含tag")
    @GetMapping
    public Result<List<ImageEntity>>  listImages() {
        // Implementation for listing images
        log.info("查询所有图片");
        return Result.success(imageService.listAll());

    }

    @Operation(summary = "分页查询图片")
    @GetMapping("/page")
    public Result<Page<ImageEntity>> listImagesByPage(@RequestParam Integer page,@RequestParam Integer size) {

        Page<ImageEntity> result = imageService.listImagesByPage(page, size);
        log.info("分页查询图片，页码：{}，每页大小：{}", page, size);
        return Result.success(result);
    }
}
