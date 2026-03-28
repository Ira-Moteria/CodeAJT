package com.mycompany.codeajt.model;

/**
 * Model representing a single freelancing opportunity fetched from Reddit or LinkedIn.
 */
public class Opportunity {

    private String title;
    private String description;
    private String source;   // "Reddit" or "LinkedIn"
    private String link;
    private String email;    // optional contact email extracted from post

    public Opportunity() {}

    public Opportunity(String title, String description, String source, String link, String email) {
        this.title = title;
        this.description = description;
        this.source = source;
        this.link = link;
        this.email = email;
    }

    public String getTitle()               { return title; }
    public void setTitle(String title)     { this.title = title; }

    public String getDescription()                   { return description; }
    public void setDescription(String description)   { this.description = description; }

    public String getSource()              { return source; }
    public void setSource(String source)   { this.source = source; }

    public String getLink()            { return link; }
    public void setLink(String link)   { this.link = link; }

    public String getEmail()             { return email; }
    public void setEmail(String email)   { this.email = email; }
}
