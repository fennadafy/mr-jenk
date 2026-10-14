package com.buy01.media_service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buy01.media_service.dto.responseDTO.APIResponse;
import com.buy01.media_service.dto.responseDTO.MediaResponse;
import com.buy01.media_service.service.MediaService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/media/images")
@RequiredArgsConstructor
public class MediaController {

    private final MediaService mediaService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<APIResponse<MediaResponse>> uploadImage(@RequestParam("file") MultipartFile file,
            @RequestParam(value = "productId", required = false) String productId, Authentication auth) {
        System.out.println("START HANDLING IMAGE UPLOAD ");
        String authID = auth.getName();
        MediaResponse resp = mediaService.uploadIMages(file, productId, authID);
        APIResponse mediaResponse = new APIResponse<>("IMAGE UPLOADES successfully", resp);
        return ResponseEntity.status(HttpStatus.OK).body(mediaResponse);
    }

}