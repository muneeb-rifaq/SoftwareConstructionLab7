package twitter;

import java.time.Instant;
import java.util.*;
import java.util.regex.*;

/**
 * Utility class for extracting data such as time ranges and mentions from tweets.
 */
public class Extract {

    /**
     * Determine the time range that covers all tweets in the list.
     *
     * Finds the earliest and latest tweet timestamps and returns them as a Timespan.
     * Throws an exception if the tweet list is empty.
     */
    public static Timespan getTimespan(List<Tweet> tweets) {
        if (tweets.isEmpty()) {
            throw new IllegalArgumentException("Tweet list cannot be empty.");
        }

        // Initialize bounds using first tweet
        Instant earliest = tweets.get(0).getTimestamp();
        Instant latest = earliest;

        // Compare timestamps of each tweet
        for (Tweet tweet : tweets) {
            Instant current = tweet.getTimestamp();
            if (current.isBefore(earliest)) {
                earliest = current;
            } else if (current.isAfter(latest)) {
                latest = current;
            }
        }

        // Return a Timespan representing [earliest, latest]
        return new Timespan(earliest, latest);
    }

    /**
     * Extract all unique mentioned usernames from the given tweets.
     *
     * A mention is any valid username starting with '@' and containing only
     * letters, digits, underscores, or hyphens. Case-insensitive.
     */
    public static Set<String> getMentionedUsers(List<Tweet> tweets) {
        Set<String> mentionedUsers = new HashSet<>();

        // Pattern: '@' followed by valid username characters, not part of a longer word
        Pattern usernamePattern = Pattern.compile("(?<![A-Za-z0-9_-])@([A-Za-z0-9_-]+)(?![A-Za-z0-9_-])");

        for (Tweet tweet : tweets) {
            String text = tweet.getText();
            Matcher matcher = usernamePattern.matcher(text);

            while (matcher.find()) {
                String user = matcher.group(1).toLowerCase(Locale.ROOT);
                mentionedUsers.add(user);
            }
        }

        return mentionedUsers;
    }
}
