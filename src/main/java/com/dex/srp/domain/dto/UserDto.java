package com.dex.srp.domain.dto;

import com.dex.srp.domain.User;

public record UserDto(
        String email,
        String username,
        Integer age) {
    public UserDto(User user) {
        this(user.getEmail(), user.getUsername(), user.getAge());
    }
}
