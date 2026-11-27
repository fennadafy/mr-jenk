package com.buy01.media_service.controller;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import lombok.RequiredArgsConstructor;

import com.buy01.media_service.dto.responseDTO.AvatarResponse;
import com.buy01.media_service.dto.responseDTO.MediaResponse;
import com.buy01.media_service.dto.responseDTO.APIResponse;
import com.buy01.media_service.service.MediaService;

@RestController
@RequestMapping("/api/media/avatars")
@RequiredArgsConstructor
public class AvatarController {

    private final MediaService mediaService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<APIResponse<AvatarResponse>> upload(@RequestPart("file") MultipartFile file,
                                                              Authentication auth) {
        AvatarResponse avatar = mediaService.uploadAvatar(file, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new APIResponse<>("Avatar uploaded successfully", avatar));
    }

    
}