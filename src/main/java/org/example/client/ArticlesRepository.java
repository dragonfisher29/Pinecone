package org.example.client;

import org.example.Article;

import java.util.List;
import java.util.concurrent.CompletableFuture;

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
     * Fetch a specific article by ID
     * @param id The article ID
     * @return The article with the specified ID
     * @throws Exception if the request fails
     */
    public Article getArticleById(Long id) throws Exception {
        return get(ARTICLES_ENDPOINT + "/" + id, Article.class);
    }
    
    /**
     * Fetch articles by read type (e.g., "short", "long")
     * @param readType The type of read to filter by
     * @return List of articles matching the read type
     * @throws Exception if the request fails
     */
    public List<Article> getArticlesByReadType(String readType) throws Exception {
        return getList(ARTICLES_ENDPOINT + "/readType/" + readType, Article.class);
    }
    
    /**
     * Fetch articles by author
     * @param author The author name to filter by
     * @return List of articles by the specified author
     * @throws Exception if the request fails
     */
    public List<Article> getArticlesByAuthor(String author) throws Exception {
        return getList(ARTICLES_ENDPOINT + "/author/" + author, Article.class);
    }
    
    /**
     * Search articles by title (contains search)
     * @param titleQuery The search query for article titles
     * @return List of articles matching the search query
     * @throws Exception if the request fails
     */
    public List<Article> searchArticlesByTitle(String titleQuery) throws Exception {
        return getList(ARTICLES_ENDPOINT + "/search?title=" + titleQuery, Article.class);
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
     * Update an existing article
     * @param id The ID of the article to update
     * @param article The updated article data
     * @return The updated article
     * @throws Exception if the request fails
     */
    public Article updateArticle(Long id, Article article) throws Exception {
        return put(ARTICLES_ENDPOINT + "/" + id, article, Article.class);
    }
    
    /**
     * Delete an article by ID
     * @param id The ID of the article to delete
     * @throws Exception if the request fails
     */
    public void deleteArticle(Long id) throws Exception {
        delete(ARTICLES_ENDPOINT + "/" + id);
    }
    
    /**
     * Fetch recent articles (limit can be specified)
     * @param limit The maximum number of articles to return
     * @return List of recent articles
     * @throws Exception if the request fails
     */
    public List<Article> getRecentArticles(int limit) throws Exception {
        return getList(ARTICLES_ENDPOINT + "/recent?limit=" + limit, Article.class);
    }
}
