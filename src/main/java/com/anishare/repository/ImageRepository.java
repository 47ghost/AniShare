package com.anishare.repository;

import com.anishare.entity.ImageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;


@Repository
public interface ImageRepository extends JpaRepository<ImageEntity, Long> {




    @Query("SELECT i FROM ImageEntity i WHERE i.artist LIKE %:keyword%")
    List<ImageEntity> findByArtistContaining(@Param("keyword") String keyword);

    @Query("SELECT i FROM ImageEntity i JOIN User u ON i.userId = u.id WHERE u.username LIKE %:keyword%")
    List<ImageEntity> findByUsernameContaining(@Param("keyword")String keyword);

    @Query("SELECT DISTINCT i FROM ImageEntity i JOIN i.tags t WHERE t.name LIKE %:keyword%")
    List<ImageEntity> findByTagNameContaining(@Param("keyword")String keyword);

    @Query("SELECT i FROM ImageEntity i WHERE " +
            "(SELECT COUNT(DISTINCT t) FROM TagEntity t WHERE t.name IN :tagNames AND t MEMBER OF i.tags) = :tagCount")
    List<ImageEntity> findByTagNamesContainingAll(@Param("tagNames")Set<String> tagNames, @Param("tagCount") long tagCount);


    @Query("SELECT i FROM ImageEntity i WHERE i.id IN :ids")
    Page<ImageEntity> findByIdIn(@Param("ids")Set<Long> resultIds, Pageable pageable);


    @Query("SELECT i FROM ImageEntity i WHERE i.userId = :id")
    Page<ImageEntity> findByUserId(Long id, Pageable pageable);
}
