package com.cooksys.social_media.services.impl;

import com.cooksys.social_media.entities.Hashtag;
import com.cooksys.social_media.entities.Tweet;
import com.cooksys.social_media.entities.User;
import com.cooksys.social_media.exceptions.BadRequestException;
import com.cooksys.social_media.exceptions.NotAuthorizedException;
import com.cooksys.social_media.exceptions.NotFoundException;
import com.cooksys.social_media.mappers.HashtagMapper;
import com.cooksys.social_media.mappers.tweet.TweetMapper;
import com.cooksys.social_media.mappers.UserMapper;
import com.cooksys.social_media.model.tweet.ContextDto;
import com.cooksys.social_media.model.tweet.HashtagDto;
import com.cooksys.social_media.model.tweet.TweetRequestDto;
import com.cooksys.social_media.model.tweet.TweetResponseDto;
import com.cooksys.social_media.model.user.CredentialsDto;
import com.cooksys.social_media.model.user.UserResponseDto;
import com.cooksys.social_media.repositories.HashtagRepository;
import com.cooksys.social_media.repositories.TweetRepository;
import com.cooksys.social_media.repositories.UserRepository;
import com.cooksys.social_media.services.TweetService;
import com.cooksys.social_media.services.UserService;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TweetServiceImpl implements TweetService {

    private final TweetRepository tweetRepository;
    private final TweetMapper tweetMapper;

    private final UserRepository userRepository;
    private final UserService userService;
    private final UserMapper userMapper;

    private final HashtagRepository hashtagRepository;
    private final HashtagMapper hashtagMapper;

    private Tweet getActiveTweetById(Integer id) {
        return tweetRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new NotFoundException("Tweet is no longer active"));
    }

    private void verifyTweetContent(String content) {
        if (content == null || content.isBlank()) {
            throw new BadRequestException("Tweet content is missing");
        }
    }

    private void setNestedReplies(Tweet tweet, List<Tweet> after, int depth) {
        if (depth != 0 && !tweet.isDeleted()) after.add(tweet);

        for (Tweet reply : tweet.getReplies()) {
            setNestedReplies(reply, after, depth + 1);
        }
    }

    private List<Tweet> getBeforeTweetChain(Tweet tweet) {
        List<Tweet> before = new LinkedList<>();

        Tweet curr = tweet.getInReplyTo();

        while (curr != null) {
            if (!curr.isDeleted()) before.addFirst(curr);
            curr = curr.getInReplyTo();
        }

        return before;
    }

    private List<Tweet> getAfterTweetChain(Tweet tweet) {
        List<Tweet> after = new ArrayList<>();
        setNestedReplies(tweet, after, 0);

        // Sort by oldest first
        after.sort(Comparator.comparing(Tweet::getPosted));
        return after;
    }

    private Set<String> extractTweetHashtags(String content) {
        return Arrays.stream(content
                .split("\\s+"))
                .filter(s -> s.startsWith("#"))
                .collect(Collectors.toSet());
    }

    private Set<String> extractTweetMentions(String content) {
        return Arrays.stream(content
                .split("\\s+"))
                .filter(s -> s.startsWith("@"))
                .collect(Collectors.toSet());
    }

    private List<Hashtag> createHashtags(Set<String> hashtags) {
        List<Hashtag> results = new ArrayList<>();
        Timestamp now = new Timestamp(System.currentTimeMillis());

        for (String hashtag : hashtags) {
            String label = hashtag.substring(1);

            Optional<Hashtag> optionalHashtag = hashtagRepository.findByLabel(label);
            if (optionalHashtag.isPresent()) {
                optionalHashtag.get().setLastUsed(now);
                results.add(optionalHashtag.get());
            } else {
                Hashtag h = new Hashtag();
                h.setLabel(label);
                h.setTweets(new ArrayList<>());
                h.setLastUsed(now);
                results.add(h);
            }
        }

        return hashtagRepository.saveAllAndFlush(results);
    }

    private List<User> mapMentionsToUsers(Set<String> mentions) {
        List<User> results = new ArrayList<>();

        for (String mentionedUsername : mentions) {
            Optional<User> user = userRepository.findByCredentials_UsernameAndDeletedFalse(mentionedUsername.substring(1));
            if (user.isPresent()) {
                results.add(user.get());
            }
        }

        return results;
    }

    // helper method to create tweet with optional inReplyTo field (used when creating simple and reply tweets)
    private Tweet createTweet(TweetRequestDto tweetRequestDto, Tweet inReplyTo) {
        verifyTweetContent(tweetRequestDto.content());

        User foundUser = userService.authenticate(tweetRequestDto.credentials());

        Tweet tweet = tweetMapper.requestDtoToEntity(tweetRequestDto);

        List<Hashtag> hashtags = createHashtags(extractTweetHashtags(tweet.getContent()));

        List<User> userMentions = mapMentionsToUsers(extractTweetMentions(tweet.getContent()));

        tweet.setAuthor(foundUser);
        tweet.setHashtags(hashtags);
        tweet.setMentionedBy(userMentions);
        tweet.setLikedBy(new ArrayList<>());
        tweet.setReposts(new ArrayList<>());
        tweet.setInReplyTo(inReplyTo);

        Tweet createdTweet = tweetRepository.saveAndFlush(tweet);

        for (User user : userMentions) {
            user.getMentions().add(createdTweet);
        }
        for (Hashtag hashtag : hashtags) {
            hashtag.getTweets().add(createdTweet);
        }

        userRepository.flush();
        hashtagRepository.flush();

        return createdTweet;
    }

    @Override
    public List<TweetResponseDto> getAllTweets() {
        return tweetMapper.entitiesToResponseDtos(tweetRepository.findAllByDeletedFalseOrderByPostedDesc());
    }

    @Override
    public TweetResponseDto createTweet(TweetRequestDto tweetRequestDto) {
        return tweetMapper.entityToResponseDto(createTweet(tweetRequestDto, null));
    }

    @Override
    public TweetResponseDto getTweetById(Integer id) {
        return tweetMapper.entityToResponseDto(getActiveTweetById(id));
    }

    @Override
    public TweetResponseDto deleteTweet(Integer id, CredentialsDto credentialsDto) {
        Tweet tweetToDelete = getActiveTweetById(id);

        User user = userService.authenticate(credentialsDto);

        if (tweetToDelete.getAuthor() != user) {
            throw new NotAuthorizedException("That user can't delete that tweet");
        }

        tweetToDelete.setDeleted(true);

        return tweetMapper.entityToResponseDto(tweetRepository.saveAndFlush(tweetToDelete));
    }

    @Override
    @Transactional
    public void likeTweet(Integer id, CredentialsDto credentialsDto) {
        Tweet tweet = getActiveTweetById(id);

        User user = userService.authenticate(credentialsDto);

        // liking a tweet more than once only counts the first time
        if (!tweet.getLikedBy().contains(user)) {
            user.getLikes().add(tweet);
            tweet.getLikedBy().add(user);
        }
    }

    @Override
    @Transactional
    public TweetResponseDto replyToTweet(Integer id, TweetRequestDto tweetRequestDto) {
        Tweet tweetBeingRepliedTo = tweetRepository.findByIdAndDeletedFalse(id).orElseThrow(() -> new BadRequestException("No active tweet found"));

        // error if credentials missing or don't match
        userService.authenticate(tweetRequestDto.credentials());

        // create tweet with inReplyTo set to original tweet
        Tweet replyTweet = createTweet(tweetRequestDto, tweetBeingRepliedTo);

        // add reply tweet to list of replies
        tweetBeingRepliedTo.getReplies().add(replyTweet);

        return tweetMapper.entityToResponseDto(tweetRepository.saveAndFlush(replyTweet));
    }

    @Override
    @Transactional
    public TweetResponseDto repostTweet(Integer id, CredentialsDto credentialsDto) {
        // find tweet being reposted
        Tweet tweetBeingReposted = getActiveTweetById(id);

        // verify user that is reposting
        User user = userService.authenticate(credentialsDto);

        // create tweet with no content for found user
        Tweet repostTweet = tweetMapper.requestDtoToEntity(new TweetRequestDto(null, credentialsDto));
        repostTweet.setAuthor(user);
        repostTweet.setLikedBy(new ArrayList<>());
        repostTweet.setReposts(new ArrayList<>());

        // set up repost relationship between both tweets
        tweetBeingReposted.getReposts().add(repostTweet);
        repostTweet.setRepostOf(tweetBeingReposted);

        return tweetMapper.entityToResponseDto(tweetRepository.saveAndFlush(repostTweet));
    }

    @Override
    public List<HashtagDto> getTweetTags(Integer id) {
        return hashtagMapper.entitiesToDto(getActiveTweetById(id).getHashtags());
    }

    @Override
    public List<UserResponseDto> getTweetLikes(Integer id) {
        return userMapper.entitiesToResponseDtos(getActiveTweetById(id).getLikedBy());
    }

    @Override
    public ContextDto getTweetContext(Integer id) {
        Tweet tweet = getActiveTweetById(id);

        List<TweetResponseDto> before = tweetMapper.entitiesToResponseDtos(getBeforeTweetChain(tweet));
        List<TweetResponseDto> after = tweetMapper.entitiesToResponseDtos(getAfterTweetChain(tweet));

        return new ContextDto(tweetMapper.entityToResponseDto(tweet), before, after);
    }

    @Override
    public List<TweetResponseDto> getTweetReplies(Integer id) {
        return tweetMapper.entitiesToResponseDtos(getActiveTweetById(id).getReplies());
    }

    @Override
    public List<TweetResponseDto> getTweetReposts(Integer id) {
        return tweetMapper.entitiesToResponseDtos(getActiveTweetById(id).getReposts());
    }

    @Override
    public List<UserResponseDto> getTweetMentions(Integer id) {
        return userMapper.entitiesToResponseDtos(getActiveTweetById(id).getMentionedBy());
    }
}
