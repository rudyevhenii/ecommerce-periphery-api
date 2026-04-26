package com.githhub.rudyevhenii.ecommerce_stationery_api.user.dto;

import com.githhub.rudyevhenii.ecommerce_stationery_api.user.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDto {
    private UUID id;
    private String email;
    private String firstName;
    private String lastName;
    private List<RoleType> roles;
}
