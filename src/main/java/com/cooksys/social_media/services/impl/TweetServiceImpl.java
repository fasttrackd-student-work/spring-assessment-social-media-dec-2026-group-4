package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.mappers.tweet.TweetMapper;
import com.cooksys.social_media.model.tweet.ContextDto;
import com.cooksys.social_media.model.tweet.HashtagDto;
import com.cooksys.social_media.model.tweet.TweetRequestDto;
import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.model.user.UserResponseDto;
import com.cooksys.social_media.repositories.TweetRepository;
import com.cooksys.social_media.services.TweetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final TweetMapper tweetMapper;

    @Override
    public List<TweetResponseDto> getAllTweets() {
        return null;
    }

    @Override
    public TweetResponseDto createTweet(TweetRequestDto tweetRequestDto) {
        return null;
    }

    @Override
    public TweetResponseDto getTweetById(Integer id) {
        return null;
    }

    @Override
    public TweetResponseDto deleteTweet(Integer id, CredentialsDto credentialsDto) {
        return null;
    }

    @Override
    public void likeTweet(Integer id, CredentialsDto credentialsDto) {
    }

    @Override
    public TweetResponseDto replyToTweet(Integer id, TweetRequestDto tweetRequestDto) {
        return null;
    }

    @Override
    public TweetResponseDto repostTweet(Integer id, CredentialsDto credentialsDto) {
        return null;
    }

    @Override
    public List<HashtagDto> getTweetTags(Integer id) {
        return null;
    }

    @Override
    public List<UserResponseDto> getTweetLikes(Integer id) {
        return null;
    }

    @Override
    public ContextDto getTweetContext(Integer id) {
        return null;
    }

    @Override
    public List<TweetResponseDto> getTweetReplies(Integer id) {
        return null;
    }

    @Override
    public List<TweetResponseDto> getTweetReposts(Integer id) {
        return null;
    }

    @Override
    public List<UserResponseDto> getTweetMentions(Integer id) {
        return null;
    }
}
