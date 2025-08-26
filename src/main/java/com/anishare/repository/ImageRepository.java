package com.anishare.repository;

import com.anishare.entity.ImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<ImageEntity, Long> {
    // 这里可以添加自定义查询方法，例如根据用户ID查询图片
    // List<ImageEntity> findByUserId(Long userId);
}
