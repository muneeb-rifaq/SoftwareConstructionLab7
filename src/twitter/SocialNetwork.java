package twitter;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SocialNetwork {

    /**
     * Guess who might follow whom, from evidence found in tweets.
     * 
     * Rule:
     *  - If user A mentions user B in a tweet (using "@B"), then A follows B.
     *  - Usernames are case-insensitive.
     *  - A user cannot follow themselves.
     *  - All usernames appearing as authors or mentions must be included in the graph.
     */
    public static Map<String, Set<String>> guessFollowsGraph(List<Tweet> tweets) {
        Map<String, Set<String>> followsGraph = new HashMap<>();

        // Regex pattern to extract mentions (case-insensitive)
        Pattern mentionPattern = Pattern.compile("(?<=@)\\w+", Pattern.CASE_INSENSITIVE);

        for (Tweet tweet : tweets) {
            String author = tweet.getAuthor().toLowerCase();

            // Find all mentioned users
            Matcher matcher = mentionPattern.matcher(tweet.getText());
            Set<String> mentionedUsers = new HashSet<>();

            while (matcher.find()) {
                String mentioned = matcher.group().toLowerCase();
                // Skip self-mentions
                if (!mentioned.equals(author)) {
                    mentionedUsers.add(mentioned);
                }
            }

            // Only add to graph if mentions exist
            if (!mentionedUsers.isEmpty()) {
                followsGraph.computeIfAbsent(author, k -> new HashSet<>()).addAll(mentionedUsers);
            }
        }

        return followsGraph;
    }

    /**
     * Find the people in a social network who have the greatest influence,
     * in the sense that they have the most followers.
     * 
     * @param followsGraph a social network (map[A] = set of people A follows)
     * @return list of users in descending order of follower count.
     */
    public static List<String> influencers(Map<String, Set<String>> followsGraph) {
        Map<String, Integer> followerCount = new HashMap<>();

        // Count followers for each person
        for (String follower : followsGraph.keySet()) {
            for (String followed : followsGraph.get(follower)) {
                followerCount.put(followed, followerCount.getOrDefault(followed, 0) + 1);
            }
            // Ensure follower also appears in the network
            followerCount.putIfAbsent(follower, followerCount.getOrDefault(follower, 0));
        }

        // Sort users by follower count (descending)
        List<String> sortedUsers = new ArrayList<>(followerCount.keySet());
        sortedUsers.sort((a, b) -> {
            int cmp = Integer.compare(followerCount.get(b), followerCount.get(a));
            if (cmp == 0) return a.compareTo(b); // tie-break alphabetically
            return cmp;
        });

        return sortedUsers;
    }
}
