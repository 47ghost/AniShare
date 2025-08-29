package com.anishare.service;

import com.anishare.dto.images.AddImageRequest;
import com.anishare.dto.images.ImageSearchRequest;
import com.anishare.dto.images.SearchByIdResponse;
import com.anishare.dto.images.UpdateImageRequest;
import com.anishare.entity.ImageEntity;
import com.anishare.entity.User;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ImageService {
    void addImage(AddImageRequest request, User uploader);

    List<ImageEntity> listAll();


    Page<ImageEntity> searchImages(ImageSearchRequest request);

    Page<ImageEntity> listImagesByPage(Integer page, Integer size, String sortBy);

    void deleteImage(Long id);

    void updateImage(UpdateImageRequest request);

    Page<ImageEntity> listMyImagesByPage(Integer page, Integer size, Long id);

    SearchByIdResponse getImageById(Long id,String visitorName);

    Boolean likeOrUnlikeImage(Long id, User user);

    Page<ImageEntity> getMyLikedImages(Long id, Integer page, Integer size);
}
