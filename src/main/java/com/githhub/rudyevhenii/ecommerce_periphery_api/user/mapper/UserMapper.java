package com.githhub.rudyevhenii.ecommerce_periphery_api.user.mapper;

import com.githhub.rudyevhenii.ecommerce_periphery_api.auth.dto.RegisterRequestDto;
import com.githhub.rudyevhenii.ecommerce_periphery_api.common.GeneratorUtils;
import com.githhub.rudyevhenii.ecommerce_periphery_api.user.RoleEntity;
import com.githhub.rudyevhenii.ecommerce_periphery_api.user.RoleType;
import com.githhub.rudyevhenii.ecommerce_periphery_api.user.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    default UserEntity toEntity(RegisterRequestDto request, GeneratorUtils gen, PasswordEncoder encoder) {
        return UserEntity.builder()
                .id(gen.uuid())
                .email(request.getEmail())
                .password(encoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .createdAt(gen.now())
                .roles(toDefaultRoleList())
                .build();
    }

    private List<RoleEntity> toDefaultRoleList() {
        return List.of(RoleEntity.builder()
                .name(RoleType.USER)
                .build());
    }
}
