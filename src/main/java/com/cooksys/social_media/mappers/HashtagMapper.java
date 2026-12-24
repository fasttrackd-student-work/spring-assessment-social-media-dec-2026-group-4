package com.cooksys.social_media.mappers;

import java.util.List;

import org.mapstruct.Mapper;

import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.model.tweet.HashtagDto;

@Mapper(componentModel = "spring")
public interface HashtagMapper {

    HashtagDto entityToDto(Hashtag hashtag); // uneeded?

    List<HashtagDto> entitiesToDto(List<Hashtag> hashtags);
}
