package com.anishare.service.impl;

import com.anishare.dto.images.AddImageRequest;
import com.anishare.dto.images.ImageSearchRequest;
import com.anishare.dto.images.SearchByIdResponse;
import com.anishare.dto.images.UpdateImageRequest;
import com.anishare.entity.ImageEntity;
import com.anishare.entity.ImageLikeEntity;
import com.anishare.entity.TagEntity;
import com.anishare.entity.User;
import com.anishare.repository.ImageLikeRepository;
import com.anishare.repository.ImageRepository;
import com.anishare.repository.TagRepository;
import com.anishare.repository.UserRepository;
import com.anishare.service.ImageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
public class ImageServiceImpl implements ImageService {


    @Autowired
    private ImageRepository imageRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private ImageLikeRepository imageLikeRepository;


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
        //CascadeType.PERSIST级联会维护image_tags中间表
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

    @Override
    public void deleteImage(Long id) {
        imageRepository.deleteById(id);

    }

    @Override
    public void updateImage(UpdateImageRequest request) {
        ImageEntity image = imageRepository.findById(request.getId())
                .orElseThrow(() -> new RuntimeException("图片未找到"));
        image.setArtist(request.getArtist());
        imageRepository.save(image);
        Set<String> updateTags= request.getTags().stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());

        //查询数据库中已存在的标签
        List<TagEntity> existingTags = tagRepository.findByNameIn(updateTags);
        Set<String> existingNames = existingTags.stream()
                .map(TagEntity::getName)
                .collect(Collectors.toSet());
        //不存在的标签
        List<TagEntity> toCreate = updateTags.stream()
                .filter(n -> !existingNames.contains(n))
                .map(n -> {
                    TagEntity t = new TagEntity();
                    t.setName(n);
                    return t;
                })
                .toList();

        //添加未有的标签进入数据库
        if (!toCreate.isEmpty()){
            tagRepository.saveAll(toCreate);
        }
        // 合并所有标签
        Set<TagEntity> allTags = new HashSet<>(existingTags);
        allTags.addAll(toCreate);

        image.setTags(allTags);
        imageRepository.save(image);

    }

    @Override
    public Page<ImageEntity> listMyImagesByPage(Integer page, Integer size, Long id) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return imageRepository.findByUserId(id, pageable);
    }


    @Transactional(readOnly = true)
    @Override
    public SearchByIdResponse getImageById(Long id,String visitorName) {
        ImageEntity image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图片未找到"));

        User uploader = userRepository.findById(image.getUserId())
                .orElseThrow(() -> new RuntimeException("用户未找到"));

        User visitor = userRepository.findByUsername(visitorName)
                .orElseThrow(() -> new RuntimeException("访问者未找到"));





        SearchByIdResponse response = new SearchByIdResponse();
        response.setId(image.getId());
        response.setUserId(image.getUserId());
        response.setUrl(image.getUrl());
        response.setArtist(image.getArtist());
        response.setLikeCount(image.getLikeCount());
        response.setCreatedAt(image.getCreatedAt().toString());
        response.setTags(image.getTags().stream().map(TagEntity::getName).collect(Collectors.toSet()));
        response.setUploaderUsername(uploader.getUsername());

        //待后续实现
        Optional<ImageLikeEntity> existingLike = imageLikeRepository.findByUserIdAndImageId(visitor.getId(),id);
        if (existingLike.isPresent()){
            response.setLikedByMe(true);
        }else
        {
        response.setLikedByMe(false);
        }
        return response;
    }



    @Transactional
    @Override
    public Boolean likeOrUnlikeImage(Long id, User user) {
        ImageEntity image = imageRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("图片不存在"));
        Optional<ImageLikeEntity> existingLike = imageLikeRepository.findByUserIdAndImageId(user.getId(), id);

        Boolean isLiked;

        if (existingLike.isPresent()) {
            // 已点赞，执行取消点赞
            imageLikeRepository.deleteByUserIdAndImageId(user.getId(), id);
            // 更新图片点赞数
            image.setLikeCount(image.getLikeCount() - 1);
            isLiked = false;
            log.info("用户{}取消点赞图片{}", user.getUsername(),id);
        } else {
            // 未点赞，执行点赞
            ImageLikeEntity like = ImageLikeEntity.builder()
                    .userId(user.getId())
                    .imageId(id)
                    .build();
            imageLikeRepository.save(like);
            // 更新图片点赞数
            image.setLikeCount(image.getLikeCount() + 1);
            isLiked = true;
            log.info("用户{}点赞图片{}", user.getUsername(),id);
        }

        imageRepository.save(image);
        return isLiked;


    }


    @Override
    public Page<ImageEntity> getMyLikedImages(Long userId, Integer page, Integer size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        // 先获取用户点赞的图片ID列表
        List<Long> likedImageIds = imageLikeRepository.findImageIdsByUserId(userId);

        if (likedImageIds.isEmpty()) {
            return Page.empty(pageable);
        }

        Set<Long> imageIds = new HashSet<>(likedImageIds);

        // 根据ID列表查询图片详情
        return imageRepository.findByIdIn(imageIds, pageable);
    }
}
