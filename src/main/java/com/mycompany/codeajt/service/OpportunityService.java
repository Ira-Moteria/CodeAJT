package com.mycompany.codeajt.service;

import com.mycompany.codeajt.model.Opportunity;
import com.mycompany.codeajt.scraper.LinkedInSearcher;
import com.mycompany.codeajt.scraper.RedditScraper;

import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates data fetching from all sources.
 * Uses a simple Factory-style approach to select which scrapers to invoke.
 */
public class OpportunityService {

    private final RedditScraper    redditScraper    = new RedditScraper();
    private final LinkedInSearcher linkedInSearcher = new LinkedInSearcher();

    /**
     * Fetches opportunities from all available sources for the given keyword.
     * Results from Reddit and LinkedIn are merged into a single list.
     *
     * @param keyword niche/domain entered by the user
     * @return combined list of opportunities
     */
    public List<Opportunity> findOpportunities(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return new ArrayList<>();
        }

        List<Opportunity> all = new ArrayList<>();

        // Fetch from Reddit
        List<Opportunity> redditResults = redditScraper.fetchOpportunities(keyword.trim());
        all.addAll(redditResults);

        // Fetch from LinkedIn via Google SERP
        List<Opportunity> linkedInResults = linkedInSearcher.fetchOpportunities(keyword.trim());
        all.addAll(linkedInResults);

        return all;
    }
}
