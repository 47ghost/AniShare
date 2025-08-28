package com.anishare.dto.images;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ImageSearchRequest {
     private String keywords;
     private Set<String> tags;
     private String sortBy="createdAt_desc";
     //private String order="desc";
     private Integer page=0;
     private Integer size=20;

     // 可选的排序枚举
     public enum SortOption {
          CREATED_AT_DESC("createdAt_desc"),    // 创建时间新到旧（默认）
          CREATED_AT_ASC("createdAt_asc"),      // 创建时间旧到新
          LIKE_COUNT_DESC("likeCount_desc");    // 点赞数高到低

          private final String value;

          SortOption(String value) {
               this.value = value;
          }

          public String getValue() {
               return value;
          }
     }
}
