package com.anishare.service.impl;

import com.anishare.dto.images.AddImageRequest;
import com.anishare.dto.images.ImageSearchRequest;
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
import org.springframework.data.domain.Sort;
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
    public Page<ImageEntity> listImagesByPage(Integer page, Integer size, String sortBy) {
        Sort sort = buildSort(sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return imageRepository.findAll(pageable);

    }

    @Transactional
    @Override
    public Page<ImageEntity> searchImages(ImageSearchRequest request) {
        Set<Long> resultIds = new HashSet<>();

        //处理关键字
        if (request.getKeywords() != null && !request.getKeywords().trim().isEmpty()) {
            String keyword = request.getKeywords().trim();

            //关键字-artist
            List<ImageEntity> artistResults = imageRepository.findByArtistContaining(keyword);
            Set<Long> artistIds = artistResults.stream().map(ImageEntity::getId).collect(Collectors.toSet());

            //关键字-username
            List<ImageEntity> usernameResults = imageRepository.findByUsernameContaining(keyword);
            Set<Long> usernameIds = usernameResults.stream().map(ImageEntity::getId).collect(Collectors.toSet());

            //关键字-tag
            List<ImageEntity> tagResults = imageRepository.findByTagNameContaining(keyword);
            Set<Long> tagIds = tagResults.stream().map(ImageEntity::getId).collect(Collectors.toSet());

            // 合并三个集合 (并集)
            resultIds.addAll(artistIds);
            resultIds.addAll(usernameIds);
            resultIds.addAll(tagIds);
        }else{
            List<ImageEntity> allImages = imageRepository.findAll();
            resultIds = allImages.stream().map(ImageEntity::getId).collect(Collectors.toSet());
        }

        //处理标签过滤
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            List<ImageEntity> tagFilteredResults = imageRepository.findByTagNamesContainingAll(
                    request.getTags(),
                    request.getTags().size()
            );
            Set<Long> tagFilteredIds = tagFilteredResults.stream()
                    .map(ImageEntity::getId)
                    .collect(Collectors.toSet());

            // 与前面的结果做交集
            resultIds.retainAll(tagFilteredIds);
        }


        if (resultIds.isEmpty()) {
            return Page.empty(PageRequest.of(request.getPage(), request.getSize()));
        }

        //排序逻辑
        Sort sort = buildSort(request.getSortBy());
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);

        Page<ImageEntity> searchResult= imageRepository.findByIdIn(resultIds, pageable);
        return searchResult;


    }

    private Sort buildSort(String sortBy) {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            sortBy = "createdAt_desc"; // 默认值
        }

        return switch (sortBy.toLowerCase()) {
            case "createdat_desc", "createdAt_desc" ->
                    Sort.by(Sort.Direction.DESC, "createdAt");
            case "createdat_asc", "createdAt_asc" ->
                    Sort.by(Sort.Direction.ASC, "createdAt");
            case "likecount_desc", "likeCount_desc" ->
                    Sort.by(Sort.Direction.DESC, "likeCount");
            default ->
                    Sort.by(Sort.Direction.DESC, "createdAt"); // 默认排序
        };
    }

}
