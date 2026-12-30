package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.repositories.HashtagRepository;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.ValidateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ValidateServiceImpl implements ValidateService {

    private final UserRepository userRepository;
    private final HashtagRepository hashtagRepository;

    @Override
    public boolean hashtagExists(String label) {
        return hashtagRepository.existsByLabel(label);
    }

    @Override
    public boolean usernameExists(String username) {
        return userRepository.existsByCredentials_UsernameAndDeletedFalse(username);
    }

    @Override
    public boolean usernameAvailable(String username) {
        return !userRepository.existsByCredentials_UsernameAndDeletedFalse(username);
    }
}
