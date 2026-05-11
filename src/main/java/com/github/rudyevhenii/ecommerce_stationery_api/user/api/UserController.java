package com.github.rudyevhenii.ecommerce_stationery_api.user.api;

import com.github.rudyevhenii.ecommerce_stationery_api.user.UserEntity;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.ChangePasswordRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UpdateUserRequestDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.dto.UserResponseDto;
import com.github.rudyevhenii.ecommerce_stationery_api.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController implements UserApi {

    private final UserService userService;

    @Override
    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> viewProfile(@AuthenticationPrincipal UserEntity user) {
        UserResponseDto response = userService.viewProfile(user.getId());
        return ResponseEntity.ok(response);
    }

    @Override
    @PatchMapping("/me")
    public ResponseEntity<UserResponseDto> updateProfile(@AuthenticationPrincipal UserEntity user,
                                                         @Valid @RequestBody UpdateUserRequestDto dto) {
        UserResponseDto response = userService.updateProfile(user.getId(), dto);
        return ResponseEntity.ok(response);
    }

    @Override
    @PatchMapping("/password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal UserEntity user,
                                               @Valid @RequestBody ChangePasswordRequestDto dto) {
        userService.changePassword(user.getId(), dto);
        return ResponseEntity.noContent()
                .build();
    }
}
