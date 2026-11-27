package com.buy01.media_service.mapper;

import java.time.Instant;

import org.springframework.stereotype.Component;

import com.buy01.media_service.dto.responseDTO.AvatarResponse;
import com.buy01.media_service.dto.responseDTO.MediaResponse;
import com.buy01.media_service.model.Media;

@Component
public class MediaMapper {

    public MediaResponse toDTO(Media m) {
        return new MediaResponse(
                m.getId(),
                m.getImagePath(),
                m.getProductId(),
                m.getOwnerId());
    }

    public AvatarResponse toAvatarDTO(Media m) {
        return new AvatarResponse(m.getId(), "/api/media/images/" + m.getId() + "/content");
    }

    public Media toEntity(String prId, String imagePath, String owenerID) {
        Media m = new Media();
        m.setImagePath(imagePath);
        m.setProductId(prId);
        m.setOwnerId(owenerID);
        m.setCreatedAt(Instant.now().toString());
        return m;
    }
}
