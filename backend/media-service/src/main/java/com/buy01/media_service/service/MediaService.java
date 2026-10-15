package com.buy01.media_service.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.buy01.media_service.repository.MediaRepository;
import com.buy01.media_service.dto.responseDTO.MediaResponse;
import lombok.RequiredArgsConstructor;
import com.buy01.media_service.dto.responseDTO.UserREsponse;
import com.buy01.media_service.dto.responseDTO.PrREsponse;


@Service
@RequiredArgsConstructor
public class MediaService {
    private final MediaRepository mediaRepository;
    private final UserServiceClient userServiceClient;
    private final ProductServiceClient productServiceCLient;

    public MediaResponse uploadIMages(MultipartFile file, String prID, String ownerID) {
        System.out.println("IN SERVICE UPLAOD IMAGE => " + file + "\n PRODUCT )=> " + prID);
        UserREsponse user = userServiceClient.getUserById(ownerID);
        PrREsponse pr = productServiceCLient.getProductBYId(prID);
        System.out.println("-----------------USER DATA => " + user);
        System.out.println("-----------------PRoduct DATA => " + pr);

        return null;
    }
}