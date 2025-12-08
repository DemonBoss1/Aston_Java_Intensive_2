package com.userservice.presentation.mapper;

import com.userservice.application.dto.UserResponse;
import com.userservice.presentation.dto.UserResponseDto;
import org.springframework.stereotype.Component;

@Component
public class PresentationUserMapper {

    public UserResponseDto toDto(UserResponse userResponse) {
        if (userResponse == null) {
            return null;
        }

        return UserResponseDto.builder()
                .id(userResponse.getId())
                .email(userResponse.getEmail())
                .username(userResponse.getName())
                .language(userResponse.getLanguage())
                .status(userResponse.getStatus())
                .createdAt(userResponse.getCreatedAt())
                .stats(null)
                .build();
    }
}