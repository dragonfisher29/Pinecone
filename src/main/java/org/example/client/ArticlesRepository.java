package org.example.client;

import java.io.File;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.example.Article;

/**
 * Repository for managing Article resources through the backend API.
 * Extends BaseHttpClient to provide article-specific operations.
 */
public class ArticlesRepository extends BaseHttpClient {
    
    private static final String ARTICLES_ENDPOINT = "/api/articles";
    
    /**
     * Constructor with default base URL (localhost:8080)
     */
    public ArticlesRepository() {
        super();
    }
    
    /**
     * Constructor with custom base URL
     * @param baseUrl The base URL of the backend API
     */
    public ArticlesRepository(String baseUrl) {
        super(baseUrl);
    }
    
    /**
     * Fetch all articles from the backend
     * @return List of all articles
     * @throws Exception if the request fails
     */
    public List<Article> getAllArticles() throws Exception {
        return getList(ARTICLES_ENDPOINT, Article.class);
    }
    
    /**
     * Fetch all articles asynchronously
     * @return CompletableFuture containing list of all articles
     */
    public CompletableFuture<List<Article>> getAllArticlesAsync() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return getAllArticles();
            } catch (Exception e) {
                throw new RuntimeException("Failed to fetch articles", e);
            }
        });
    }
    
    /**
     * Create a new article
     * @param article The article to create
     * @return The created article with any server-assigned values
     * @throws Exception if the request fails
     */
    public Article createArticle(Article article) throws Exception {
        return post(ARTICLES_ENDPOINT, article, Article.class);
    }
    
    /**
     * Create a new article with an optional image file using multipart form data.
     */
    public Article createArticleWithImage(Article article, File imageFile) throws Exception {
        return postMultipart(ARTICLES_ENDPOINT, article, imageFile, Article.class);
    }

    /**
     * Update an existing article
     * @param id The ID of the article to update
     * @param article The updated article data
     * @return The updated article
     * @throws Exception if the request fails
     */
    public Article updateArticle(Long id, Article article) throws Exception {
        return put(ARTICLES_ENDPOINT + "/" + id, article, Article.class);
    }
}
