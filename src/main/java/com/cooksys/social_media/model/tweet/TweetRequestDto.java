package com.cooksys.social_media.model.tweet;

import com.cooksys.social_media.model.user.CredentialsDto;

public record TweetRequestDto(
        String content,
        CredentialsDto credentials
) {}
