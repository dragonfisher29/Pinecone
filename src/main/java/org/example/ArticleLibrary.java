package org.example;

import org.example.client.ArticlesRepository;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ArticleLibrary {
    private static final ArticlesRepository repository = new ArticlesRepository();
    
    /**
     * Get all published articles from the database (synchronous)
     * Falls back to sample data if the API is unavailable
     */
    public static List<Article> getAllArticles() {
        try {
            // Try to fetch from API
            List<Article> articles = repository.getAllArticles();
            
            // Filter to only show published articles
            return articles.stream()
                    .filter(article -> article.getPublished() != null && article.getPublished())
                    .toList();
        } catch (Exception e) {
            System.err.println("Failed to fetch articles from API: " + e.getMessage());
            System.out.println("Using fallback sample data...");
            return getFallbackArticles();
        }
    }
    
    /**
     * Get all articles asynchronously (recommended for UI)
     * Calls the success callback on the JavaFX thread with the articles
     * Calls the error callback on the JavaFX thread if there's an error
     */
    public static void getAllArticlesAsync(Consumer<List<Article>> onSuccess, Consumer<String> onError) {
        new Thread(() -> {
            try {
                List<Article> articles = repository.getAllArticles();
                
                // Filter to only show published articles
                List<Article> publishedArticles = articles.stream()
                        .filter(article -> article.getPublished() != null && article.getPublished())
                        .toList();
                
                // Update UI on JavaFX thread
                Platform.runLater(() -> onSuccess.accept(publishedArticles));
            } catch (Exception e) {
                System.err.println("Failed to fetch articles from API: " + e.getMessage());
                // Update UI on JavaFX thread with error
                Platform.runLater(() -> {
                    if (onError != null) {
                        onError.accept(e.getMessage());
                    } else {
                        // Fallback to sample data
                        onSuccess.accept(getFallbackArticles());
                    }
                });
            }
        }).start();
    }
    
    /**
     * Fallback sample articles when the API is unavailable
     */
    private static List<Article> getFallbackArticles() {
        List<Article> articles = new ArrayList<>();

        Article chlamydiaBasics = new Article(
                "Chlamydia: The basics",
                "Short Read",
                "Simple info on chlamydia: symptoms, testing, and treatment.",
                """
                        Chlamydia is a common sexually transmitted infection (STI). It is caused by bacteria.
                        
                        Many people with chlamydia do not have symptoms. That is why testing matters.
                        
                        Testing is usually a urine sample or a swab. Treatment is antibiotics.
                        
                        Fun fact:
                        Most people who test positive feel completely normal.
                        """,
                "Dr. Jane Smith",
                "January 15, 2026"
        );
        chlamydiaBasics.setMinAge(16);
        chlamydiaBasics.setMaxAge(25);
        chlamydiaBasics.setSex(null);
        chlamydiaBasics.setSexualOrientation(null);
        articles.add(chlamydiaBasics);

        Article hivTesting = new Article(
                "HIV: Testing and prevention",
                "Long Read",
                "Clear facts about HIV, how testing works, and how to reduce risk.",
                """
                        HIV is a virus that affects the immune system.
                        
                        HIV is not spread by hugging, sharing food, or using the same toilet.
                        It spreads through certain body fluids, like blood and sexual fluids.
                        
                        Testing is the only way to know your status. Modern treatment helps people live long, healthy lives.
                        
                        Fun fact:
                        With effective treatment, the virus can become undetectable.
                        """,
                "Dr. John Doe",
                "January 20, 2026"
        );
        hivTesting.setMinAge(18);
        hivTesting.setMaxAge(null);
        hivTesting.setSex(null);
        hivTesting.setSexualOrientation(null);
        articles.add(hivTesting);

        return articles;
    }
}
