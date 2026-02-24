package org.example;

import java.util.ArrayList;
import java.util.List;

public class Search {
    
    public static List<Article> searchArticles(String keyword) {
        List<Article> results = new ArrayList<>();
        List<Article> articles = ArticleLibrary.getAllArticles();
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        
        String searchTerm = keyword.toLowerCase();
        
        for (Article article : articles) {
            if (articleContainsKeyword(article, searchTerm)) {
                results.add(article);
            }
        }
        
        return results;
    }
    
    private static boolean articleContainsKeyword(Article article, String keyword) {
        if (article.getTitle() != null && article.getTitle().toLowerCase().contains(keyword)) {
            return true;
        }
        if (article.getShortDescription() != null && article.getShortDescription().toLowerCase().contains(keyword)) {
            return true;
        }
        if (article.getFullContent() != null && article.getFullContent().toLowerCase().contains(keyword)) {
            return true;
        }
        if (article.getAuthor() != null && article.getAuthor().toLowerCase().contains(keyword)) {
            return true;
        }
        return false;
    }
}
