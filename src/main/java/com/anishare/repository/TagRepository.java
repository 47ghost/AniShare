package com.anishare.repository;

import com.anishare.entity.TagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.HTML;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TagRepository extends JpaRepository<TagEntity,Long> {
    Optional<TagEntity> findByName(String name);

    List<TagEntity> findByNameIn(Set<String> names);


}
