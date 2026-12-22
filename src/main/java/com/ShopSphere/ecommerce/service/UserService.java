package com.ShopSphere.ecommerce.service;

import com.ShopSphere.ecommerce.dto.response.UserResponse;
import com.ShopSphere.ecommerce.entity.User;
import com.ShopSphere.ecommerce.mapper.UserMapper;
import com.ShopSphere.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found!"
                ));

        return userMapper.toResponse(user);
    }
}
