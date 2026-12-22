package com.cooksys.social_media.model.tweet;

import java.util.List;

public record ContextDto(
        TweetResponseDto target,
        List<TweetResponseDto> before,
        List<TweetResponseDto> after
) {}
