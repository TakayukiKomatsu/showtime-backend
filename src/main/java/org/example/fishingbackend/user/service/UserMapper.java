package org.example.fishingbackend.user.service;

import org.example.fishingbackend.role.entity.RoleEntity;
import org.example.fishingbackend.user.dto.UserResponse;
import org.example.fishingbackend.user.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserResponse toResponse(UserEntity entity) {
        Set<String> roleNames = entity.getRoles().stream()
                .map(RoleEntity::getName)
                .collect(Collectors.toSet());

        return new UserResponse(
                entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.isActive(),
                entity.getOrganization().getId(),
                roleNames,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
