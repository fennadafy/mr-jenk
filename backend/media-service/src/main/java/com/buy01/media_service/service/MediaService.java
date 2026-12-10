package com.buy01.media_service.service;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.media_service.repository.MediaRepository;
import com.buy01.media_service.dto.responseDTO.AvatarResponse;
import com.buy01.media_service.dto.responseDTO.MediaResponse;
import lombok.RequiredArgsConstructor;

import com.buy01.media_service.dto.responseDTO.UserREsponse;
import com.buy01.media_service.exception.AppException;
import com.buy01.media_service.mapper.MediaMapper;
import com.buy01.media_service.model.Media;
import com.buy01.media_service.dto.responseDTO.PrREsponse;
import com.buy01.media_service.dto.responseDTO.StoredImage;

import org.apache.tika.Tika;
import com.buy01.media_service.constants.MediaConstants;

@Slf4j
@Service
@RequiredArgsConstructor
public class MediaService {

    private final MediaRepository mediaRepository;
    private final UserServiceClient userServiceClient;
    private final ProductServiceClient productServiceCLient;
    private final MediaMapper mediaMapper;
    private final ImageStorageSErvice storageSErvice;
    private final Tika tika = new Tika();

    public List<MediaResponse> uploadIMages(List<MultipartFile> files, String prID, String ownerID) {
        System.out.println("IN SERVICE UPLAOD IMAGE => " + files + "\n PRODUCT )=> " + prID);
        UserREsponse user = userServiceClient.getUserById(ownerID);
        PrREsponse pr = productServiceCLient.getProductBYId(prID);

        if (!pr.ownerId().equals(user.id())) {
            throw new AppException("only the product owner can upload images for this product", HttpStatus.FORBIDDEN);
        }

        if (files == null || files.isEmpty()) {
            throw new AppException("AT least one image is required", HttpStatus.BAD_REQUEST);
        }

        for (MultipartFile f : files) {
            validateImg(f);
        }

        List<MediaResponse> mediaLIst = new ArrayList<>();

        for (MultipartFile f : files) {
            String imagePath = storageSErvice.uploadIMage(f, "products/" + prID + "/" + UUID.randomUUID());
            Media savedMedia = mediaRepository.save(mediaMapper.toEntity(prID, imagePath, ownerID));

            mediaLIst.add(mediaMapper.toDTO(savedMedia));
        }

        return mediaLIst;
    }

    public AvatarResponse uploadAvatar(MultipartFile file, String ownerID) {
        validateImg(file); // checks image

        Optional<Media> oldAvatar = mediaRepository.findByOwnerIdAndProductIdIsNull(ownerID); // remember the old avatar

        String imagePath = storageSErvice.uploadIMage(file, "avatars/" + ownerID + "/" + UUID.randomUUID()); // store
                                                                                                             // the new
                                                                                                             // file
        Media saved = mediaRepository.save(mediaMapper.toEntity(null, imagePath, ownerID)); // and its record

        oldAvatar.ifPresent(this::deleteOldAvatar); // only now remove the old ones

        return mediaMapper.toAvatarDTO(saved);
    }

    private void deleteOldAvatar(Media oldAvatar) {
        try {
            storageSErvice.deleteImage(oldAvatar.getImagePath()); // the file first
            mediaRepository.delete(oldAvatar); // then the record
        } catch (RuntimeException e) {
            log.warn("Could not delete old avatar {}", oldAvatar.getId()); // the new avatar is already saved: not fatal
        }
    }

    private void validateImg(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException("iMAGE file cannot be empty", HttpStatus.BAD_REQUEST);
        }

        if (file.getSize() > MediaConstants.MAX_IMAGE_SIZE) {
            throw new AppException("IMage size must not exceed 2MB", HttpStatus.BAD_REQUEST);
        }
        if (!isTrueImage(file)) {
            throw new AppException("Only valid image files are allowed", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        }
    }

    private boolean isTrueImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }

        try (InputStream is = new BufferedInputStream(file.getInputStream())) {
            // tika reads the first few magic bytes of the file stream
            String detectedMimeType = tika.detect(is);

            // Check if the detected MIME type is present in our image whitelist
            return MediaConstants.ALLOWED_IMAGE_TYPES.contains(detectedMimeType);
        } catch (IOException e) {
            throw new AppException("unable to read the uploaded file", HttpStatus.BAD_REQUEST);
        }
    }

    public List<MediaResponse> getImages(String prID) {
        List<MediaResponse> images = mediaRepository.findByProductId(prID).stream().map(mediaMapper::toDTO).toList();
        return images;
    }

    public StoredImage getImageContent(String id) {

        Media media = mediaRepository.findById(id)
                .orElseThrow(() -> new AppException("Image not found", HttpStatus.NOT_FOUND));

        StoredImage stored = storageSErvice.downloadImage(media.getImagePath());

        String detectedType = tika.detect(stored.bytes());

        if (!MediaConstants.ALLOWED_IMAGE_TYPES.contains(detectedType)) {
            throw new AppException("Invalid image", HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        }

        return new StoredImage(stored.bytes(), detectedType);
    }

    public Map<String, List<MediaResponse>> getImagesByPrIds(List<String> prIds) {
        if (prIds == null || prIds.isEmpty()) {
            throw new AppException("product id not exist", HttpStatus.NOT_FOUND);
        }

        Map<String, List<MediaResponse>> images = mediaRepository.findByProductIdIn(prIds).stream()
                .collect(Collectors.groupingBy(Media::getProductId,
                        Collectors.mapping(mediaMapper::toDTO, Collectors.toList())));
        return images;
    }

    public void deleteImages(String prID, List<String> fileIds, String ownerID) {
        if (fileIds == null || fileIds.isEmpty()) {
            throw new AppException("at least one image id is required", HttpStatus.BAD_REQUEST);
        }

        List<String> uniqueFileIds = fileIds.stream().filter(Objects::nonNull)
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .distinct()
                .toList();

        if (uniqueFileIds.isEmpty()) {
            throw new AppException("at least one valid image ID is required", HttpStatus.BAD_REQUEST);
        }

        UserREsponse user = userServiceClient.getUserById(ownerID);
        PrREsponse pr = productServiceCLient.getProductBYId(prID);

        if (!pr.ownerId().equals(user.id())) {
            throw new AppException("Only the product owner can delete images for this product", HttpStatus.FORBIDDEN);
        }

        List<Media> images = mediaRepository.findByProductIdAndIdIn(prID, uniqueFileIds);

        Set<String> foundIds = images.stream().map(Media::getId)
                .collect(Collectors.toSet());

        if (!foundIds.containsAll(uniqueFileIds)) {
            throw new AppException("one or more images were not found for this product", HttpStatus.NOT_FOUND);
        }

        for (Media image : images) {
            storageSErvice.deleteImage(image.getImagePath());
        }

        mediaRepository.deleteAll(images);
    }

    public void deleteAllPrImages(String productId) {
        List<Media> images = mediaRepository.findByProductId(productId);

        if (images.isEmpty()) {
            log.info("No images FOUND {}", productId);
            return;
        }

        log.info("Deleting {} images for product {}", images.size(), productId);

        for (Media image : images) {
            storageSErvice.deleteImage(image.getImagePath());
        }
        mediaRepository.deleteAll(images);
        log.info("Successfully deleted all images for product {}", productId);
    }
}
