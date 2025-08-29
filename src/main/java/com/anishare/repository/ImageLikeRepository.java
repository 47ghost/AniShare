package com.anishare.repository;


import com.anishare.entity.ImageLikeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ImageLikeRepository extends JpaRepository<ImageLikeEntity,Long> {


    Optional<ImageLikeEntity> findByUserIdAndImageId(Long userId, Long imageId);


    void deleteByUserIdAndImageId(Long id, Long id1);


    @Query("SELECT il.imageId FROM ImageLikeEntity il WHERE il.userId = :userId ORDER BY il.createdAt DESC")
    List<Long> findImageIdsByUserId(@Param("userId")Long userId);



    // 统计某图片的点赞数
    long countByImageId(Long imageId);
}
