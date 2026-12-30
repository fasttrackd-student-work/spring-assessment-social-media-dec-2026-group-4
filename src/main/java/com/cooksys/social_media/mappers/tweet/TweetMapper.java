package com.cooksys.social_media.mappers.tweet;
import com.cooksys.social_media.entities.Tweet;
import com.cooksys.social_media.mappers.UserMapper;
import com.cooksys.social_media.model.tweet.TweetRequestDto;
import com.cooksys.social_media.model.tweet.TweetResponseDto;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring", uses = UserMapper.class)
public interface TweetMapper {
    TweetResponseDto entityToResponseDto(Tweet tweet);
    List<TweetResponseDto> entitiesToResponseDtos(List<Tweet> tweets);
    Tweet requestDtoToEntity(TweetRequestDto dto);
}
