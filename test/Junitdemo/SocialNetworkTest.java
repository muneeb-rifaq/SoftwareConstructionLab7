package Junitdemo;



import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.Test;

import twitter.SocialNetwork;
import twitter.Tweet;


public class SocialNetworkTest {

    private static final Instant time1 = Instant.parse("2020-01-01T12:00:00Z");
    private static final Instant time2 = Instant.parse("2020-01-02T12:00:00Z");

    // ---------- Tests for guessFollowsGraph() ----------

    // 1.	Empty List of Tweets: Ensures that an empty list results in an empty graph.
    @Test
    public void testEmptyListYieldsEmptyGraph() {
        List<Tweet> tweets = List.of();
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertTrue(graph.isEmpty(), "Expected empty graph for empty tweet list");
    }

    // 2.	Tweets Without Mentions: Verifies that tweets with no mentions do not add entries to the graph.
    @Test
    public void testTweetsWithoutMentions() {
        Tweet tweet = new Tweet(1, "Alice", "Just a normal tweet", time1);
        List<Tweet> tweets = List.of(tweet);
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);
        assertFalse(graph.containsKey("Alice"), "Alice should not follow anyone");
    }

    // 3.	Single Mention: Tests whether a user who mentions someone is correctly added to the graph.
    @Test
    public void testSingleMention() {
        Tweet tweet = new Tweet(1, "Alice", "Hello @Bob", time1);
        List<Tweet> tweets = List.of(tweet);
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(tweets);

        assertTrue(graph.containsKey("alice"));
        assertTrue(graph.get("alice").contains("bob"), "Alice should follow Bob");
    }

    // 4.	Multiple Mentions: Checks if multiple mentioned users are linked to the tweet author.
    @Test
    public void testMultipleMentions() {
        Tweet tweet = new Tweet(1, "Alice", "Hey @Bob and @Charlie", time1);
        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(List.of(tweet));

        assertEquals(Set.of("bob", "charlie"), graph.get("alice"),
                "Alice should follow both Bob and Charlie");
    }

    // 5.	Multiple Tweets from One User: Ensures that repeated mentions from the same user are captured.
    @Test
    public void testMultipleTweetsSameUser() {
        Tweet t1 = new Tweet(1, "Alice", "Hi @Bob", time1);
        Tweet t2 = new Tweet(2, "Alice", "Yo @Charlie", time2);

        Map<String, Set<String>> graph = SocialNetwork.guessFollowsGraph(List.of(t1, t2));
        assertEquals(Set.of("bob", "charlie"), graph.get("alice"));
    }

    // ---------- Tests for influencers() ----------

    // 6. Empty Graph
    @Test
    public void testInfluencersEmptyGraph() {
        Map<String, Set<String>> followsGraph = new HashMap<>();
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue(influencers.isEmpty(), "No influencers in empty graph");
    }

    // 7. Single User Without Followers
    @Test
    public void testSingleUserNoFollowers() {
        Map<String, Set<String>> followsGraph = Map.of("alice", Set.of());
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertEquals(List.of("alice"), influencers, "Alice should appear even if no followers");
    }

    // 8. Single Influencer
    @Test
    public void testSingleInfluencer() {
        Map<String, Set<String>> followsGraph = Map.of(
            "alice", Set.of("bob"),
            "charlie", Set.of("bob")
        );
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertEquals("bob", influencers.get(0), "Bob should be most influential");
    }

    // 9. Multiple Influencers
    @Test
    public void testMultipleInfluencersOrder() {
        Map<String, Set<String>> followsGraph = Map.of(
            "alice", Set.of("bob", "charlie"),
            "dave", Set.of("bob")
        );
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertEquals("bob", influencers.get(0), "Bob should have the most followers");
        assertTrue(influencers.containsAll(List.of("bob", "charlie")));
    }

    // 10. Tied Influence
    @Test
    public void testTiedInfluence() {
        Map<String, Set<String>> followsGraph = Map.of(
            "alice", Set.of("bob"),
            "charlie", Set.of("dave")
        );
        List<String> influencers = SocialNetwork.influencers(followsGraph);
        assertTrue(influencers.containsAll(List.of("bob", "dave")),
                "Both Bob and Dave should be influencers with equal followers");
    }
}

