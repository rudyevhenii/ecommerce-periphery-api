package com.github.rudyevhenii.ecommerce_stationery_api.user.mapper;

import com.github.rudyevhenii.ecommerce_stationery_api.user.RoleEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UpdateUserRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UserResponseDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserResponseDto toDto(UserEntity entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void toUpdateEntity(UpdateUserRequestDto dto, @MappingTarget UserEntity entity);

    default String mapRoleToString(RoleEntity role) {
        return role.getName().name();
    }
}
