package com.mycompany.codeajt.scraper;

import com.mycompany.codeajt.model.Opportunity;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fetches freelancing opportunities from Reddit using the official Reddit OAuth2 API.
 * Original logic preserved; adapted to return List<Opportunity> instead of printing.
 */
public class RedditScraper {

    private static final String CLIENT_ID     = "QCGhGg3BqCKScUztUrP6sw";
    private static final String CLIENT_SECRET = "LmA2uHQceqF-y2fEuq_ljML9czXDtA";
    private static final String SUBREDDIT     = "forhire";
    private static final int    LIMIT         = 5;

    private static final HttpClient client = HttpClient.newHttpClient();

    /**
     * Entry point called by OpportunityService.
     * @param keyword niche entered by the user (e.g. "AI")
     * @return list of Opportunity objects from Reddit
     */
    public List<Opportunity> fetchOpportunities(String keyword) {
        List<Opportunity> results = new ArrayList<>();
        try {
            String token = getAccessToken();
            results = fetchRedditPosts(token, SUBREDDIT, keyword);
        } catch (Exception e) {
            System.err.println("[RedditScraper] Error fetching opportunities: " + e.getMessage());
        }
        return results;
    }

    // ── OAuth2 token ──────────────────────────────────────────────────────────

    private String getAccessToken() throws Exception {
        String auth        = CLIENT_ID + ":" + CLIENT_SECRET;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://www.reddit.com/api/v1/access_token"))
                .header("Authorization", "Basic " + encodedAuth)
                .header("User-Agent", "windows:com.ohm.redditfetcher:v1.0 (by /u/ohmpatel)")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials"))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body();

        Pattern pattern = Pattern.compile("\"access_token\"\\s*:\\s*\"((?:[^\"\\\\]++|\\\\.)*+)\"");
        Matcher matcher = pattern.matcher(body);

        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new RuntimeException("Failed to extract access_token: " + body);
    }

    // ── Post fetching ─────────────────────────────────────────────────────────

    private List<Opportunity> fetchRedditPosts(String token, String subreddit, String keyword) throws Exception {
        List<Opportunity> list = new ArrayList<>();

        String encodedKeyword = URLEncoder.encode(keyword, StandardCharsets.UTF_8);
        String url = "https://oauth.reddit.com/r/" + subreddit + "/search?q=" + encodedKeyword
                   + "&restrict_sr=1&sort=new&limit=" + LIMIT;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + token)
                .header("User-Agent", "windows:com.ohm.redditfetcher:v1.0 (by /u/ohmpatel)")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body();

        if (!body.contains("\"children\"")) {
            return list;
        }

        Pattern postPattern = Pattern.compile("\"kind\"\\s*:\\s*\"t3\"\\s*,\\s*\"data\"\\s*:\\s*\\{");
        Matcher postMatcher = postPattern.matcher(body);

        while (postMatcher.find()) {
            int start = postMatcher.end();
            int end   = Math.min(start + 4000, body.length());
            String chunk = body.substring(start, end);

            String title     = extractRegex(chunk, "\"title\"\\s*:\\s*\"((?:[^\"\\\\]++|\\\\.)*+)\"");
            String author    = extractRegex(chunk, "\"author\"\\s*:\\s*\"((?:[^\"\\\\]++|\\\\.)*+)\"");
            String permalink = extractRegex(chunk, "\"permalink\"\\s*:\\s*\"((?:[^\"\\\\]++|\\\\.)*+)\"");
            String selftext  = extractRegex(chunk, "\"selftext\"\\s*:\\s*\"((?:[^\"\\\\]++|\\\\.)*+)\"");

            if (title == null) continue;

            // Build description from selftext (truncate to 300 chars for display)
            String description = (selftext != null && !selftext.isBlank())
                    ? selftext.substring(0, Math.min(300, selftext.length())) + "..."
                    : "No description available.";

            String link = (permalink != null)
                    ? "https://reddit.com" + permalink
                    : "https://reddit.com/r/" + subreddit;

            // Try to extract contact email from selftext
            String[] contact = extractContact(selftext);
            String email = contact[0];

            // Also try fetching from first comment if no email found
            if (email == null && permalink != null) {
                try {
                    String firstComment = fetchFirstComment(token, permalink);
                    email = extractContact(firstComment)[0];
                } catch (Exception ignored) {}
            }

            list.add(new Opportunity(title, description, "Reddit", link, email));
        }

        return list;
    }

    // ── Helper methods (original logic preserved) ─────────────────────────────

    private String fetchFirstComment(String token, String permalink) throws Exception {
        String cleanPermalink = permalink.replace("\\/", "/");
        String commentsUrl    = "https://oauth.reddit.com" + cleanPermalink + ".json?limit=5";

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(commentsUrl))
                .header("Authorization", "Bearer " + token)
                .header("User-Agent", "windows:com.ohm.redditfetcher:v1.0 (by /u/ohmpatel)")
                .GET()
                .build();

        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        return extractRegex(res.body(), "\"body\"\\s*:\\s*\"((?:[^\"\\\\]++|\\\\.)*+)\"");
    }

    private String extractRegex(String text, String patternStr) {
        if (text == null) return null;
        Pattern pattern = Pattern.compile(patternStr, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1)
                    .replace("\\n", " ")
                    .replace("\\\"", "\"")
                    .replace("\\/", "/");
        }
        return null;
    }

    private String[] extractContact(String text) {
        if (text == null) return new String[]{null, null};
        Pattern emailPattern = Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-z]{2,}");
        Matcher emailMatcher = emailPattern.matcher(text);
        String email = emailMatcher.find() ? emailMatcher.group() : null;

        Pattern urlPattern = Pattern.compile("https?://[^\\s\"\\\\]+");
        Matcher urlMatcher = urlPattern.matcher(text);
        String website = urlMatcher.find() ? urlMatcher.group() : null;

        return new String[]{email, website};
    }
}
