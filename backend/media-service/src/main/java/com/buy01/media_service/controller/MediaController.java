package com.buy01.media_service.controller;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
import com.buy01.media_service.dto.responseDTO.StoredImage;

@RestController
@RequestMapping("/api/media/images")
@AllArgsConstructor
public class MediaController {

    private final MediaService mediaService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<APIResponse<List<MediaResponse>>> uploadImage(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "prID", required = false) String prID, Authentication auth) {
        // System.out.println("START HANDLING IMAGE UPLOAD ");
        String authID = auth.getName();
        List<MediaResponse> resp = mediaService.uploadIMages(files, prID, authID);
        APIResponse mediaResponse = new APIResponse<>("IMAGES UPLOADEd successfully", resp);
        return ResponseEntity.status(HttpStatus.CREATED).body(mediaResponse);
    }

    @GetMapping("/{prID}")
    public ResponseEntity<APIResponse<List<MediaResponse>>> getIMagesByProduct(@PathVariable String prID) {
        System.out.println("====================START GETTING IMAGE ");
        List<MediaResponse> images = mediaService.getImages(prID);
        System.out.println("================================[2] IN MEDIA CONTROLLER");
        APIResponse<List<MediaResponse>> resp = new APIResponse<>("images retrieved successfully", images);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/products")
    public ResponseEntity<APIResponse<Map<String, List<MediaResponse>>>> getIMagesByProducts(
            @RequestBody List<String> productIds) {
        Map<String, List<MediaResponse>> images = mediaService.getImagesByPrIds(productIds);
        APIResponse<Map<String, List<MediaResponse>>> resp = new APIResponse<>("product images retrieved successfully",
                images);
        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/products/{prID}")
    public ResponseEntity<APIResponse<Void>> deleteImages(@PathVariable String prID, @RequestBody List<String> fileIds,
            Authentication auth) {

        mediaService.deleteImages(prID, fileIds, auth.getName());
        APIResponse<Void> resp = new APIResponse<>("Images deleted successfully", null);
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/{id}/content")
    public ResponseEntity<byte[]> getImageContent(@PathVariable String id) {

        StoredImage image = mediaService.getImageContent(id);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .header("X-Content-Type-Options", "nosniff")
                .body(image.bytes());
    }
}
