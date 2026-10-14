package com.buy01.media_service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.media_service.repository.MediaRepository;
import com.buy01.media_service.dto.responseDTO.MediaResponse;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class MediaService {
    private final MediaRepository mediaRepository;

    public MediaResponse uploadIMages(MultipartFile file, String productID, String ownerID) {
        System.out.println("IN SERVICE UPLAOD IMAGE => " + file + "\n PRODUCT )=> " + productID);
        return null;
    }
}