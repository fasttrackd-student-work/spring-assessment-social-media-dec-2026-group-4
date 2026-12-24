package com.cooksys.social_media.model.user;

public record UserRequestDto(
        CredentialsDto credentials,
        ProfileDto profile
) {}
