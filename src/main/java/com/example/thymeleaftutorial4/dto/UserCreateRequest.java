package com.example.thymeleaftutorial4.dto;

import com.example.thymeleaftutorial4.enums.Role;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserCreateRequest {

    private String username;

    private String password;

    private Role role = Role.USER;

    private boolean active = true;
}
