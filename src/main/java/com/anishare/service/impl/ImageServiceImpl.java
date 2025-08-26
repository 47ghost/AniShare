package com.anishare.service.impl;

import com.anishare.dto.images.AddImageRequest;
import com.anishare.entity.ImageEntity;
import com.anishare.entity.TagEntity;
import com.anishare.entity.User;
import com.anishare.repository.ImageRepository;
import com.anishare.repository.TagRepository;
import com.anishare.service.ImageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@Slf4j
@Service
public class ImageServiceImpl implements ImageService {


    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private TagRepository tagRepository;

    @Transactional
    @Override
    public void addImage(AddImageRequest request, User uploader) {
        ImageEntity newImage = new ImageEntity();
        newImage.setArtist(request.getArtist());
        newImage.setUrl(request.getUrl());
        newImage.setLikeCount(0L);
        newImage.setUserId(uploader.getId());

        //1.清洗标签名字
        Set<String> names = request.getTags().stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());


        //2.查询数据库中已存在的标签
        List<TagEntity> existingTags = tagRepository.findByNameIn(names);
        Set<String> existingNames = existingTags.stream()
                .map(TagEntity::getName)
                .collect(Collectors.toSet());

        //3.不存在的标签
        List<TagEntity> toCreate = names.stream()
                .filter(n -> !existingNames.contains(n))
                .map(n -> {
                    TagEntity t = new TagEntity();
                    t.setName(n);
                    return t;
                })
                .toList();

        //4.添加未有的标签进入数据库
        if (!toCreate.isEmpty()){
            tagRepository.saveAll(toCreate);
        }
        // 合并所有标签(新建而不使用existingTags的addAll(toCreate)是为了避免并发修改异常，具体与JPA的底层实现有关)
        Set<TagEntity> allTags = new HashSet<>(existingTags);
        allTags.addAll(toCreate);

        //现在所有的标签被添加到数据库tags表内

        newImage.setTags(allTags);
        imageRepository.save(newImage);

    }

    @Override
    public List<ImageEntity> listAll() {
        return imageRepository.findAll();
    }

    @Override
    public Page<ImageEntity> listImagesByPage(Integer page, Integer size) {
        Pageable pageable= PageRequest.of(page,size);
        return imageRepository.findAll(pageable);
    }
}
