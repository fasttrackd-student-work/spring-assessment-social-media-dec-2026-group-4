package com.cooksys.social_media.services.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.UserService;
import com.cooksys.social_media.mappers.UserMapper;

import lombok.RequiredArgsConstructor;

import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.exceptions.BadRequestException;
import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.model.user.UserRequestDto;
import com.cooksys.social_media.model.user.UserResponseDto;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userMapper.entitiesToResponseDtos(userRepository.findAllByDeletedFalse());
    }

    @Override
    public UserResponseDto createUser(UserRequestDto userRequestDto) {
        // error if credentials, profile, username, password, or email missing
        if (userRequestDto.credentials() == null || userRequestDto.profile() == null || userRequestDto.credentials().username() == null 
            || userRequestDto.credentials().password() == null || userRequestDto.profile().email() == null) {
                throw new BadRequestException("All fields are required");
        }
        Optional<User> optionalUser = userRepository.findByCredentials_Username(userRequestDto.credentials().username());
        // error if user has username already and is not deleted
        if (optionalUser.isPresent()) {
            User existingUser = optionalUser.get();
            if (!existingUser.isDeleted()) {
                throw new BadRequestException("Username already exists");
            }
            // reactivate user if user was deleted
            existingUser.setDeleted(false);
            return userMapper.entityToResponseDto(userRepository.saveAndFlush(existingUser));
        }
        else {
            User user = userMapper.requestDtoToEntity(userRequestDto);
            user.setDeleted(false);
            return userMapper.entityToResponseDto(userRepository.saveAndFlush(user));
        }
    }

    @Override
    public UserResponseDto getUser(String username) {

        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);
        
        // no active user, throw error
        if (optionalUser.isEmpty() || optionalUser.get().isDeleted()) {
            throw new BadRequestException("No active user found");
        }

        return userMapper.entityToResponseDto(optionalUser.get());
    }

    @Override
    public UserResponseDto updateUser(UserRequestDto userRequestDto, String username) {
        return null;
    }

    @Override
    public UserResponseDto deleteUser(CredentialsDto credentialsDto, String username) {
        return null;
    }

    @Override
    public void followUser(CredentialsDto credentialsDto, String username) {

    }

    @Override
    public void unfollowUser(CredentialsDto credentialsDto, String username) {

    }

    @Override
    public List<TweetResponseDto> getFeed(String username) {
        return null;
    }

    @Override
    public List<TweetResponseDto> getTweets(String username) {
        return null;
    }

    @Override
    public List<TweetResponseDto> getMentions(String username) {
        return null;
    }

    @Override
    public List<UserResponseDto> getFollowers(String username) {
        return null;
    }

    @Override
    public List<UserResponseDto> getFollowing(String username) {
        return null;
    }
}
