package com.example.demo.users;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class UserDto {
    private UUID id;
    private String email;
    private String username;
}
