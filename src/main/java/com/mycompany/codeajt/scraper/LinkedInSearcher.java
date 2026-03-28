package com.mycompany.codeajt.scraper;

import com.mycompany.codeajt.model.Opportunity;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fetches LinkedIn job opportunities using SerpApi (Google Search API).
 * Sign up free at https://serpapi.com → get your API key → paste below.
 * Free tier gives 100 searches/month.
 */
public class LinkedInSearcher {

    // Get your free key at https://serpapi.com/manage-api-key
    private static final String SERP_API_KEY = "YOUR_SERPAPI_KEY"; // ← replace this

    private static final HttpClient client = HttpClient.newHttpClient();

    /**
     * Called by OpportunityService with the user's keyword.
     */
    public List<Opportunity> fetchOpportunities(String keyword) {
        List<Opportunity> results = new ArrayList<>();
        try {
            results = searchViaSerp(keyword);
        } catch (Exception e) {
            System.err.println("[LinkedInSearcher] Error: " + e.getMessage());
        }
        return results;
    }

    private List<Opportunity> searchViaSerp(String keyword) throws Exception {
        // Search Google for LinkedIn job posts matching the keyword
        String query        = "site:linkedin.com/jobs/view " + keyword + " freelance";
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);

        String url = "https://serpapi.com/search.json"
                   + "?engine=google"
                   + "&q=" + encodedQuery
                   + "&num=6"
                   + "&api_key=" + SERP_API_KEY;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body();

        if (!body.contains("\"organic_results\"")) {
            System.err.println("[LinkedInSearcher] No organic_results. Response: "
                    + body.substring(0, Math.min(400, body.length())));
            return new ArrayList<>();
        }

        return parseOrganicResults(body);
    }

    /**
     * Parses the organic_results array from SerpApi JSON response.
     * Each result has: title, snippet, link
     */
    private List<Opportunity> parseOrganicResults(String json) {
        List<Opportunity> list = new ArrayList<>();

        // Extract the organic_results array block
        int start = json.indexOf("\"organic_results\"");
        if (start == -1) return list;

        String section = json.substring(start);

        Pattern titlePattern   = Pattern.compile("\"title\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*?)\"");
        Pattern snippetPattern = Pattern.compile("\"snippet\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*?)\"");
        Pattern linkPattern    = Pattern.compile("\"link\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*?)\"");

        List<String> titles   = collectMatches(titlePattern.matcher(section));
        List<String> snippets = collectMatches(snippetPattern.matcher(section));
        List<String> links    = collectMatches(linkPattern.matcher(section));

        int count = Math.min(titles.size(), Math.min(snippets.size(), links.size()));

        for (int i = 0; i < count; i++) {
            list.add(new Opportunity(
                unescape(titles.get(i)),
                unescape(snippets.get(i)),
                "LinkedIn",
                unescape(links.get(i)),
                null
            ));
        }

        return list;
    }

    private List<String> collectMatches(Matcher matcher) {
        List<String> matches = new ArrayList<>();
        while (matcher.find()) matches.add(matcher.group(1));
        return matches;
    }

    private String unescape(String text) {
        if (text == null) return "";
        return text.replace("\\n", " ").replace("\\\"", "\"").replace("\\/", "/");
    }
}
