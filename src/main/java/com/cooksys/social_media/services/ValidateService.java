package com.cooksys.social_media.services;

public interface ValidateService {
    boolean hashtagExists(String label);

    boolean usernameExists(String username);

    boolean usernameAvailable(String username);
}
