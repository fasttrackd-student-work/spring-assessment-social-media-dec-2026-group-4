package com.cooksys.social_media.model.user;

import java.sql.Timestamp;

public record UserResponseDto(
        String username,
        ProfileDto profile,
        Timestamp joined
) {}
