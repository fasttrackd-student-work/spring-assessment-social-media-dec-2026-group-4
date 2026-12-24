package com.cooksys.social_media.mappers;

import org.mapstruct.Mapper;

import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.embeddables.Credentials;

@Mapper(componentModel = "spring")
public interface CredentialsMapper {

    Credentials dToToEntity(CredentialsDto credentialsDto);

    CredentialsDto entityToDto(Credentials credentials);

}
