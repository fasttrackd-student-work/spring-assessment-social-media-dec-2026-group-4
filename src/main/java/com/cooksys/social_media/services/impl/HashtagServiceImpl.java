package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.repositories.TweetRepository;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cooksys.social_media.model.tweet.HashtagDto;
import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.repositories.HashtagRepository;
import com.cooksys.social_media.services.HashtagService;
import com.cooksys.social_media.mappers.HashtagMapper;
import com.cooksys.social_media.mappers.tweet.TweetMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HashtagServiceImpl implements HashtagService {

    private final TweetRepository tweetRepository;
    private final HashtagRepository hashtagRepository;
    private final HashtagMapper hashtagMapper;
    private final TweetMapper tweetMapper;

    @Override
    public List<HashtagDto> getAllHashtags() {
        return hashtagMapper.entitiesToDto(hashtagRepository.findAll());
    }

    @Override
    public List<TweetResponseDto> getAllTweetsUsingHashtag(String label) {
        return tweetMapper.entitiesToResponseDtos(tweetRepository.findAllByDeletedFalseAndHashtagsLabel(label));
    }

}
