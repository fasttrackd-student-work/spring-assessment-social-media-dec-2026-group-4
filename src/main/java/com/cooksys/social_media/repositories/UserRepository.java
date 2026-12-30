package com.cooksys.social_media.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cooksys.social_media.entities.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    Optional<User> findByCredentials_Username(String username);

    Optional<User> findByCredentials_UsernameAndDeletedFalse(String username);

    List<User> findAllByDeletedFalse();

    boolean existsByCredentials_UsernameAndDeletedFalse(String username);
}
