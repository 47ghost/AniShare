package com.anishare.dto.images;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchByIdResponse {

    private Long id;
    private Long userId;
    private String url;
    private String artist;
    private Set<String> tags;
    private Long likeCount;
    private String createdAt;


    private String uploaderUsername;
    private Boolean likedByMe;

}
