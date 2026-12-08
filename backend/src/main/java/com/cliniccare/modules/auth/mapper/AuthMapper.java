package com.cliniccare.modules.auth.mapper;

import com.cliniccare.modules.auth.dto.response.UserProfileResponse;
import com.cliniccare.modules.auth.entity.User;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public UserProfileResponse toUserProfileResponse(User user) {
        List<String> roles = user.getRoles().stream()
                .map(role -> role.getName().name())
                .sorted()
                .toList();

        return UserProfileResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .enabled(user.isEnabled())
                .roles(roles)
                .createdAt(user.getCreatedAt())
                .build();
    }
}
