package com.cooksys.social_media.mappers;

import org.mapstruct.Mapper;

import com.cooksys.social_media.embeddables.Profile;
import com.cooksys.social_media.model.user.ProfileDto;

@Mapper(componentModel="spring")
public interface ProfileMapper {
    Profile DtoToEntity(ProfileDto profileDto);
    ProfileDto entityToDto(Profile profile);

}
