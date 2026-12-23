package com.cooksys.social_media.services;

import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;

import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.model.user.UserRequestDto;
import com.cooksys.social_media.model.user.UserResponseDto;

import com.cooksys.social_media.entities.User;

public interface UserService {
    List<User> getAllUsers();
    
    UserResponseDto createUser(UserRequestDto userRequestDto);

    UserResponseDto getUser(String username);

    UserResponseDto updateUser(UserRequestDto userRequestDto);

    User deleteUser(CredentialsDto credentialsDto);

    void followUser(CredentialsDto credentialsDto, String username);

    void unfollowUser(CredentialsDto credentialsDto, String username);

    List<TweetResponseDto> getFeed(String username);

    List<TweetResponseDto> getTweets(String username);

    List<TweetResponseDto> getMentions(String username);

    List<UserResponseDto> getFollowers(@PathVariable String username);

    List<UserResponseDto> getFollowing(String username);
}
