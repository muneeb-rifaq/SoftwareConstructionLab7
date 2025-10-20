package twitter;

import java.util.ArrayList;
import java.util.List;

public class Filter {

    // Returns a list of tweets written by the specified username (case-insensitive)
    public static List<Tweet> writtenBy(List<Tweet> tweets, String username) {
        List<Tweet> result = new ArrayList<>();
        for (Tweet tweet : tweets) {
            if (tweet.getAuthor().equalsIgnoreCase(username)) {
                result.add(tweet);
            }
        }
        return result;
    }

    // Returns a list of tweets that fall within the given time span (inclusive)
    public static List<Tweet> inTimespan(List<Tweet> tweets, Timespan timespan) {
        List<Tweet> result = new ArrayList<>();
        for (Tweet tweet : tweets) {
            if (!tweet.getTimestamp().isBefore(timespan.getStart()) &&
                !tweet.getTimestamp().isAfter(timespan.getEnd())) {
                result.add(tweet);
            }
        }
        return result;
    }

    // Returns a list of tweets containing at least one of the given words (case-insensitive)
    public static List<Tweet> containing(List<Tweet> tweets, List<String> words) {
        List<Tweet> result = new ArrayList<>();
        if (words.isEmpty())
            return result;

        for (Tweet tweet : tweets) {
            String text = tweet.getText().toLowerCase();
            for (String word : words) {
                String lowerWord = word.toLowerCase();

                // Match whole words strictly, ignoring punctuation issues
                if (text.matches("(?i)(^|[^a-z0-9])" + java.util.regex.Pattern.quote(lowerWord) + "([^a-z0-9]|$)")) {
                    result.add(tweet);
                    break;
                }
            }
        }
        return result;
    }
}
