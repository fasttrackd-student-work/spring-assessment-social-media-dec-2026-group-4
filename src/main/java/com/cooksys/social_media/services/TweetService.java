package com.cooksys.social_media.services;

import com.cooksys.social_media.model.tweet.ContextDto;
import com.cooksys.social_media.model.tweet.HashtagDto;
import com.cooksys.social_media.model.tweet.TweetRequestDto;
import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.model.user.UserResponseDto;

import java.util.List;

public interface TweetService {
    List<TweetResponseDto> getAllTweets();

    TweetResponseDto createTweet(TweetRequestDto tweetRequestDto);

    TweetResponseDto getTweetById(Integer id);

    TweetResponseDto deleteTweet(Integer id, CredentialsDto credentialsDto);

    void likeTweet(Integer id, CredentialsDto credentialsDto);

    TweetResponseDto replyToTweet(Integer id, TweetRequestDto tweetRequestDto);

    TweetResponseDto repostTweet(Integer id, CredentialsDto credentialsDto);

    List<HashtagDto> getTweetTags(Integer id);

    List<UserResponseDto> getTweetLikes(Integer id);

    ContextDto getTweetContext(Integer id);

    List<TweetResponseDto> getTweetReplies(Integer id);

    List<TweetResponseDto> getTweetReposts(Integer id);

    List<UserResponseDto> getTweetMentions(Integer id);
}
