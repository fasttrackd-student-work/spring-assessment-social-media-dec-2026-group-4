package com.cooksys.social_media.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.UserService;
import com.cooksys.social_media.mappers.UserMapper;
import com.cooksys.social_media.mappers.tweet.TweetMapper;
import com.cooksys.social_media.mappers.CredentialsMapper;
import com.cooksys.social_media.mappers.ProfileMapper;
import lombok.RequiredArgsConstructor;
import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.entities.Tweet;
import com.cooksys.social_media.exceptions.BadRequestException;
import com.cooksys.social_media.exceptions.NotAuthorizedException;
import com.cooksys.social_media.exceptions.NotFoundException;
import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.model.user.UserRequestDto;
import com.cooksys.social_media.model.user.UserResponseDto;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final CredentialsMapper credentialsMapper;
    private final ProfileMapper profileMapper;
    private final TweetMapper tweetMapper;

    // helper method to get user by username
    private User getUserByUsername(String username) {
        Optional<User> optionalUser = userRepository.findByCredentials_Username(username);

        // no active user, throw error
        if (optionalUser.isEmpty() || optionalUser.get().isDeleted()) {
            throw new NotFoundException("No active user found");
        }
        return optionalUser.get();
    }

    // helper method that checks if credential is null or any credential value is null/blank 
    private void validateCredentialsPresent(CredentialsDto credentialsDto) {
        if (credentialsDto == null || credentialsDto.username() == null || credentialsDto.username().isBlank() || credentialsDto.password() == null || credentialsDto.password().isBlank()) {
            throw new BadRequestException("Credentials are required");
        }
    }

    private void validateCredentialsMatch(CredentialsDto credentialsDto, User user) {
        if (!credentialsDto.password().equals(user.getCredentials().getPassword()) || !credentialsDto.username().equals(user.getCredentials().getUsername())) {
            throw new NotAuthorizedException("Credentials don't match");
        }
    }

    @Override
    public User authenticate(CredentialsDto credentialsDto) {
        validateCredentialsPresent(credentialsDto);

        User foundUser = getUserByUsername(credentialsDto.username());
        validateCredentialsMatch(credentialsDto, foundUser);

        return foundUser;
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userMapper.entitiesToResponseDtos(userRepository.findAllByDeletedFalse());
    }

    @Override
    public UserResponseDto createUser(UserRequestDto userRequestDto) {
        // error if credentials is null or username or password null/blank
        validateCredentialsPresent(userRequestDto.credentials());

        // error if profile is null or email is null/blank
        if (userRequestDto.profile() == null || userRequestDto.profile().email() == null || userRequestDto.profile().email().isBlank()) {
            throw new BadRequestException("Profile and email are required");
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
        } else {
            User user = userMapper.requestDtoToEntity(userRequestDto);
            user.setCredentials(credentialsMapper.dtoToEntity(userRequestDto.credentials()));
            user.setProfile(profileMapper.dtoToEntity(userRequestDto.profile()));
            user.setMentions(new ArrayList<>());
            user.setLikes(new ArrayList<>());
            user.setDeleted(false);
            return userMapper.entityToResponseDto(userRepository.saveAndFlush(user));
        }
    }

    @Override
    public UserResponseDto getUser(String username) {
        return userMapper.entityToResponseDto(getUserByUsername(username));
    }

    @Override
    public UserResponseDto updateUser(UserRequestDto userRequestDto, String username) {
        // error if no such active user
        User foundUser = getUserByUsername(username);

        // error if credentials is null or any fields in credentials are null/blank
        validateCredentialsPresent(userRequestDto.credentials());

        // error if credentials don't match
        validateCredentialsMatch(userRequestDto.credentials(), foundUser);

        // erorr if profile is null
        if (userRequestDto.profile() == null) {
            throw new BadRequestException("Profile missing");
        }

        // update profile fields is not null or empty
        String requestEmail = userRequestDto.profile().email();
        String requestPhone = userRequestDto.profile().phone();
        String requestFirstName = userRequestDto.profile().firstName();
        String requestLastName = userRequestDto.profile().lastName();

        if (requestEmail != null && !requestEmail.isBlank()) {
            foundUser.getProfile().setEmail(requestEmail);
        }
        if (requestPhone != null && !requestPhone.isBlank()) {
            foundUser.getProfile().setPhone(requestPhone);
        }
        if (requestFirstName != null && !requestFirstName.isBlank()) {
            foundUser.getProfile().setFirstName(requestFirstName);
        }
        if (requestLastName != null && !requestLastName.isBlank()) {
            foundUser.getProfile().setLastName(requestLastName);
        }

        return userMapper.entityToResponseDto(userRepository.saveAndFlush(foundUser));
    }

    @Override
    public UserResponseDto deleteUser(CredentialsDto credentialsDto, String username) {
        // error if no such active user
        User foundUser = getUserByUsername(username);

        // error when credentials dont match
        validateCredentialsMatch(credentialsDto, foundUser);

        // save the user as it was before deleting
        UserResponseDto userBeforeDeleting = userMapper.entityToResponseDto(foundUser);

        // soft delete user
        foundUser.setDeleted(true);
        userRepository.saveAndFlush(foundUser);

        // return the user as it was before deleting
        return userBeforeDeleting;
    }

    @Override
    @Transactional
    public void followUser(CredentialsDto credentialsDto, String username) {
        User requestingUser = getUserByUsername(credentialsDto.username());

        validateCredentialsPresent(credentialsDto);

        validateCredentialsMatch(credentialsDto, requestingUser);

        User userToFollow = getUserByUsername(username);

        if (requestingUser.getFollowing().contains(userToFollow))
            throw new BadRequestException("Already following user");

        requestingUser.getFollowing().add(userToFollow);
        userToFollow.getFollowers().add(requestingUser);
    }

    @Override
    @Transactional
    public void unfollowUser(CredentialsDto credentialsDto, String username) {
        User requestingUser = getUserByUsername(credentialsDto.username());

        validateCredentialsPresent(credentialsDto);

        validateCredentialsMatch(credentialsDto, requestingUser);

        User userToUnfollow = getUserByUsername(username);

        if (!requestingUser.getFollowing().contains(userToUnfollow))
            throw new BadRequestException("Already not following user");

        requestingUser.getFollowing().remove(userToUnfollow);
        userToUnfollow.getFollowers().remove(requestingUser);
    }

    @Override
    public List<TweetResponseDto> getFeed(String username) {
        // error if no such active user
        User foundUser = getUserByUsername(username);

        // get all tweets of user
        List<Tweet> tweets = foundUser.getTweets();

        // get all tweets of who user is following
        for (User following : foundUser.getFollowing()) {
            tweets.addAll(following.getTweets());
        }
        
        return tweetMapper.entitiesToResponseDtos(tweets);
    }

    @Override
    public List<TweetResponseDto> getTweets(String username) {
        // error if no such active user
        User foundUser = getUserByUsername(username);
        
        return tweetMapper.entitiesToResponseDtos(foundUser.getTweets());
    }

    @Override
    public List<TweetResponseDto> getMentions(String username) {
        // error if no such active user
        User foundUser = getUserByUsername(username);
        
        return tweetMapper.entitiesToResponseDtos(foundUser.getMentions());
    }

    @Override
    public List<UserResponseDto> getFollowers(String username) {
        // error if no such active user
        User foundUser = getUserByUsername(username);
        
        return userMapper.entitiesToResponseDtos(foundUser.getFollowers());
    }

    @Override
    public List<UserResponseDto> getFollowing(String username) {
        // error if no such active user
        User foundUser = getUserByUsername(username);
        
        return userMapper.entitiesToResponseDtos(foundUser.getFollowing());
    }
}
