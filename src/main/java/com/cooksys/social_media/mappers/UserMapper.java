package com.cooksys.social_media.mappers;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.cooksys.social_media.model.user.UserRequestDto;
import com.cooksys.social_media.model.user.UserResponseDto;
import com.cooksys.social_media.entities.User;

@Mapper(componentModel="spring")
public interface UserMapper {
    User requestDtoToEntity(UserRequestDto userRequestDto);

    @Mapping(source = "credentials.username", target = "username")
    UserResponseDto entityToResponseDto(User user);
    
    List<UserResponseDto> entitiesToResponseDtos(List<User> users);

    User responseToEntity(UserResponseDto userResponseDto);

}
