package com.cooksys.social_media.services;

import java.util.List;

import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.model.user.UserRequestDto;
import com.cooksys.social_media.model.user.UserResponseDto;

public interface UserService {
    User authenticate(CredentialsDto credentialsDto);

    List<UserResponseDto> getAllUsers();

    UserResponseDto createUser(UserRequestDto userRequestDto);

    UserResponseDto getUser(String username);

    UserResponseDto updateUser(UserRequestDto userRequestDto, String username);

    UserResponseDto deleteUser(CredentialsDto credentialsDto, String username);

    void followUser(CredentialsDto credentialsDto, String username);

    void unfollowUser(CredentialsDto credentialsDto, String username);

    List<TweetResponseDto> getFeed(String username);

    List<TweetResponseDto> getTweets(String username);

    List<TweetResponseDto> getMentions(String username);

    List<UserResponseDto> getFollowers(String username);

    List<UserResponseDto> getFollowing(String username);
}
