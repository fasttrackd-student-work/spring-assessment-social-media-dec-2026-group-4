package com.cooksys.social_media.mappers;

import org.mapstruct.Mapper;

import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.model.tweet.HashtagDto;

@Mapper(componentModel = "spring")
public interface HashtagMapper {
    
    Hashtag dtoToEntity(HashtagDto hashtagDto);

    HashtagDto entityToDto(Hashtag hashtag);
}
