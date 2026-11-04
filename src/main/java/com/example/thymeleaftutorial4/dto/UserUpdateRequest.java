package com.example.thymeleaftutorial4.dto;

import com.example.thymeleaftutorial4.enums.Role;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserUpdateRequest {

    private String username;

    private String newPassword;

    private Role role;

    private Boolean active;
}