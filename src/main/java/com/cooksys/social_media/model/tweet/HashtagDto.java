package com.cooksys.social_media.model.tweet;

import java.sql.Timestamp;

public record HashtagDto(
        String label,
        Timestamp firstUsed,
        Timestamp lastUsed
) {}
