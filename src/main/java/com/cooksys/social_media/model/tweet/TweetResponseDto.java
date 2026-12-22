package com.cooksys.social_media.model.tweet;

import com.cooksys.social_media.model.user.UserResponseDto;

import java.sql.Timestamp;

public record TweetResponseDto(
        Integer id,
        UserResponseDto author,
        Timestamp posted,
        String content,
        TweetResponseDto inReplyTo,
        TweetResponseDto repostOf
) {}
