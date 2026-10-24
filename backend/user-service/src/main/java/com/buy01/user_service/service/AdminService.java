package com.buy01.user_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.buy01.user_service.dto.AdminUserResponse;
import com.buy01.user_service.exception.ForbiddenOperationException;
import com.buy01.user_service.exception.UserNotFoundException;
import com.buy01.user_service.model.Role;
import com.buy01.user_service.model.User;
import com.buy01.user_service.repository.UserRepository;

@Service
public class AdminService {
    private final UserRepository userRepository;
    private static final int MAX_PAGE_SIZE = 100;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    public void delete(String adminId, String targetId) {
        userRepository.delete(loadModeratable(adminId, targetId));
    }

    public Page<AdminUserResponse> listUsers(int page, int size) {
        Pageable pageable = PageRequest.of(Math.max(page, 0),
                Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by("createdAt").descending());
        return userRepository.findAll(pageable).map(AdminUserResponse::from);
    }

    private User loadModeratable(String adminId, String targetId) {
        User target = userRepository.findById(targetId).orElseThrow(UserNotFoundException::new);
        if (target.getId().equals(adminId)) {
            throw new ForbiddenOperationException("You cannot moderate your own account");
        }
        if (target.getRole() == Role.ADMIN) {
            throw new ForbiddenOperationException("Admin accounts cannot be moderated");
        }
        return target;
    }
}