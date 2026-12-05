package com.saad.authservice.records;

import com.saad.authservice.dto.UserDto;

public record AuthResponse(String accessToken, UserDto user) {}

