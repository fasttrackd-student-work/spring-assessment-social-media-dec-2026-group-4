package com.cooksys.social_media.repositories;

import com.cooksys.social_media.entities.Tweet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TweetRepository extends JpaRepository<Tweet, Integer> {
    List<Tweet> findAllByDeletedFalseOrderByPostedDesc();
    Optional<Tweet> findByIdAndDeletedFalse(Integer id);
    List<Tweet> findAllByDeletedFalseAndHashtagsLabel(String label);
}
