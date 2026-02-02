package org.example;

public class Article {
    private String title;
    private String readType;
    private String shortDescription;
    private String fullContent;
    private String author;
    private String date;

    public Article(String title, String readType, String shortDescription, String fullContent, String author, String date) {
        this.title = title;
        this.readType = readType;
        this.shortDescription = shortDescription;
        this.fullContent = fullContent;
        this.author = author;
        this.date = date;
    }

    public String getTitle() {
        return title;
    }

    public String getReadType() {
        return readType;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public String getFullContent() {
        return fullContent;
    }

    public String getAuthor() {
        return author;
    }

    public String getDate() {
        return date;
    }
}
