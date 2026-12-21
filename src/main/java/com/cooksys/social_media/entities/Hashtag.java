package com.cooksys.social_media.entities;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;

import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@Data
public class Hashtag {

    @Id
    @GeneratedValue
    private Integer id;

    @Column(nullable = false, unique = false)
    private String label;

    private LocalDateTime firstUsed;

    private LocalDateTime lastUsed;

    @ManyToMany(mappedBy = "hashtags")
    private List<Tweet> tweets;
}
