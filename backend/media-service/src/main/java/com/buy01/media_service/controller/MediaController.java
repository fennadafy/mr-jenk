package com.buy01.media_service.controller;

import java.util.List;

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

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import com.buy01.media_service.dto.responseDTO.PrREsponse;

@RestController
@RequestMapping("/api/media/images")
@AllArgsConstructor
public class MediaController {

    private final MediaService mediaService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<APIResponse<List<MediaResponse>>> uploadImage(@RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "prID", required = false) String prID, Authentication auth) {
        // System.out.println("START HANDLING IMAGE UPLOAD ");
        String authID = auth.getName();
        List<MediaResponse> resp = mediaService.uploadIMages(files, prID, authID);
        APIResponse mediaResponse = new APIResponse<>("IMAGES UPLOADEd successfully", resp);
        return ResponseEntity.status(HttpStatus.CREATED).body(mediaResponse);
    }
}