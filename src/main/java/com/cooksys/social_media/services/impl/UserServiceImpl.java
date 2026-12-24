package com.cooksys.social_media.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.UserService;

import lombok.RequiredArgsConstructor;

import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.model.user.UserRequestDto;
import com.cooksys.social_media.model.user.UserResponseDto;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public List<User> getAllUsers() {
        return null;
    }

    @Override
    public UserResponseDto createUser(UserRequestDto userRequestDto) {
        return null;
    }

    @Override
    public UserResponseDto getUser(String username) {
        return null;
    }

    @Override
    public UserResponseDto updateUser(UserRequestDto userRequestDto) {
        return null;
    }

    @Override
    public UserResponseDto deleteUser(CredentialsDto credentialsDto) {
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
