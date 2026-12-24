package com.cooksys.social_media.services;

import java.util.List;

import com.cooksys.social_media.model.tweet.HashtagDto;
import com.cooksys.social_media.model.tweet.TweetResponseDto;

public interface HashtagService {
    List<HashtagDto> getAllHashtags();

    List<TweetResponseDto> getAllTweetsUsingHashtag(String label);
}
