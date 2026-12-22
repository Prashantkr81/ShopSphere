
package com.ShopSphere.ecommerce.mapper;

import com.ShopSphere.ecommerce.dto.request.RegisterRequest;
import com.ShopSphere.ecommerce.dto.response.UserResponse;
import com.ShopSphere.ecommerce.entity.User;
import com.ShopSphere.ecommerce.enums.UserRole;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(RegisterRequest request) {

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        // Never accept role from registration request
        user.setRole(UserRole.CUSTOMER);
        user.setEnabled(true);

        return user;
    }

    public UserResponse toResponse(User user) {

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
