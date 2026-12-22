package dev.sachin.userauthservice.dto;

import dev.sachin.userauthservice.model.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserDto {

    private Long id;
    private String email;
    private Role role;
}
