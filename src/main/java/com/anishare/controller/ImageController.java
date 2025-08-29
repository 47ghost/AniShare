package com.anishare.controller;


import com.anishare.dto.Result;
import com.anishare.dto.images.AddImageRequest;
import com.anishare.dto.images.ImageSearchRequest;
import com.anishare.dto.images.SearchByIdResponse;
import com.anishare.dto.images.UpdateImageRequest;
import com.anishare.entity.ImageEntity;
import com.anishare.entity.User;
import com.anishare.service.ImageService;
import com.anishare.service.UserService;
import com.anishare.util.ByAuthen;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;



@Slf4j
@RestController
@RequestMapping("/images")
public class ImageController {


    @Autowired
    private UserService userService;

    @Autowired
    private ImageService imageService;

    @Autowired
    private RestTemplate restTemplate;



    @Operation(summary = "添加新图片")
    @PostMapping
    public Result<Void> addImage(@RequestBody AddImageRequest request, @AuthenticationPrincipal UserDetails userDetails) {
        User uploader = userService.findByUsername(userDetails.getUsername());
        imageService.addImage(request, uploader);
        log.info("用户{}添加了新图片", uploader.getUsername());
        return Result.success();
    }


    @Operation(summary = "默认查询")
    @GetMapping("/defaultload")
    public Result<Page<ImageEntity>>  listImagesByPage(@RequestParam Integer page, @RequestParam Integer size,@RequestParam String sortBy) {
        Page<ImageEntity> result = imageService.listImagesByPage(page, size,sortBy);
        log.info("用户({})默认加载(排序方式{})第{}页图片，页大小{}", ByAuthen.getUserName(),sortBy,page,size);
        return Result.success(result);

    }

    @Operation(summary = "分页查询图片")
    @PostMapping("/search")
    public Result<Page<ImageEntity>> searchImagesByPage(@RequestBody ImageSearchRequest request) {

        Page<ImageEntity> result = imageService.searchImages(request);
        log.info("用户({})分页查询图片，页码{},数量{}",ByAuthen.getUserName(),request.getPage(),request.getSize());
        return Result.success(result);
    }

    @Operation(summary = "查询当前用户图片")
    @GetMapping("/myimages")
    public Result<Page<ImageEntity>> listMyImagesByPage(@RequestParam Integer page, @RequestParam Integer size,@AuthenticationPrincipal UserDetails userDetails) {
        User uploader = userService.findByUsername(userDetails.getUsername());
        Page<ImageEntity> result = imageService.listMyImagesByPage(page, size,uploader.getId());
        return Result.success(result);
    }


    @Operation(summary = "根据id查询图片详细信息")
    @GetMapping("/{id}")
    public Result<SearchByIdResponse> getImageById(@PathVariable Long id) {
        String visitorName= ByAuthen.getUserName();
        SearchByIdResponse response= imageService.getImageById(id,visitorName);
        log.info("用户({})查询图片--id{}",visitorName, id);
        return Result.success(response);
    }

    @Operation(summary = "图片代理接口")
    @GetMapping("/proxy")
    public ResponseEntity<byte[]> proxyImage(@RequestParam String url) {
        log.info("代理请求的URL: {}", url);
        // 创建 RestTemplate 并配置请求头
        HttpHeaders headers = new HttpHeaders();

        // 设置更完整的请求头来模拟真实浏览器
        headers.set("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");
        headers.set("Accept", "image/webp,image/apng,image/*,*/*;q=0.8");
        headers.set("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8");
        headers.set("Accept-Encoding", "gzip, deflate, br");
        headers.set("Cache-Control", "no-cache");
        headers.set("Pragma", "no-cache");

        // 从URL中提取域名作为Referer
        try {
            java.net.URL parsedUrl = new java.net.URL(url);
            String referer = parsedUrl.getProtocol() + "://" + parsedUrl.getHost();
            headers.set("Referer", referer);
        } catch (Exception e) {
            // 如果解析失败，设置为空
            headers.set("Referer", "");
        }

        HttpEntity<String> entity = new HttpEntity<>(headers);

        // 获取图片数据
        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                byte[].class
        );

        // 设置响应头
        HttpHeaders responseHeaders = new HttpHeaders();
        if (response.getHeaders().getContentType() != null) {
            responseHeaders.setContentType(response.getHeaders().getContentType());
        }
        responseHeaders.set("Cache-Control", "max-age=86400");
        responseHeaders.set("Access-Control-Allow-Origin", "*");

        log.info("用户({})通过代理访问图片: {}", ByAuthen.getUserName(), url);

        return ResponseEntity.ok()
                .headers(responseHeaders)
                .body(response.getBody());
    }

    @Operation(summary = "删除图片")
    @DeleteMapping("/{id}")
    public Result<Void> deleteImage(@PathVariable Long id) {
        imageService.deleteImage(id);
        log.info("用户{}删除了图片--id{}",ByAuthen.getUserName(), id);
        return Result.success();
    }

    @Operation(summary = "更新图片信息")
    @PutMapping
    public Result<Void> upDateImage(@RequestBody UpdateImageRequest request){
        imageService.updateImage(request);
        log.info("用户{}更新了图片--id{}",ByAuthen.getUserName(), request.getId());
        return Result.success();
    }

    @Operation(summary = "点赞/取消点赞")
    @PostMapping("/like/{id}")
    public Result<Boolean> likeOrUnlikeImage(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        Boolean result=imageService.likeOrUnlikeImage(id, user);
        return Result.success(result);

    }


    @Operation(summary = "查询我喜欢的图片")
    @GetMapping("/liked")
    public Result<Page<ImageEntity>> getMyLikedImages(
            @RequestParam Integer page,
            @RequestParam Integer size,
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        Page<ImageEntity> result = imageService.getMyLikedImages(user.getId(), page, size);
        log.info("用户{}查询喜欢的图片，页码{}，大小{}", user.getUsername(), page, size);
        return Result.success(result);
    }



}
