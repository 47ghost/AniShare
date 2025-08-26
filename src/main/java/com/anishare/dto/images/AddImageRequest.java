package com.anishare.dto.images;



import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddImageRequest {

    @Schema(description = "图片url")
    private String url;

    @Schema(description = "画师")
    private String artist;

    @Schema(description = "标签列表")
    private List<String> tags;
}
