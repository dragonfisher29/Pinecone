package com.pinecone.controller;

import com.pinecone.entity.Article;
import com.pinecone.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*") // Configure appropriate CORS policy for production
public class ArticleController {
    
    private final ArticleService articleService;
    
    /**
     * GET /api/articles - Get all articles
     */
    @GetMapping
    public ResponseEntity<List<Article>> getAllArticles(
            @RequestParam(required = false) Boolean publishedOnly) {
        log.info("GET /api/articles - publishedOnly: {}", publishedOnly);
        
        List<Article> articles;
        if (Boolean.TRUE.equals(publishedOnly)) {
            articles = articleService.getPublishedArticles();
        } else {
            articles = articleService.getAllArticles();
        }
        
        return ResponseEntity.ok(articles);
    }
    
    /**
     * GET /api/articles/{id} - Get article by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Article> getArticleById(@PathVariable Long id) {
        log.info("GET /api/articles/{}", id);
        
        return articleService.getArticleById(id)
                .map(article -> {
                    // Increment view count when article is accessed
                    articleService.incrementViewCount(id);
                    return ResponseEntity.ok(article);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * GET /api/articles/readType/{readType} - Get articles by read type
     */
    @GetMapping("/readType/{readType}")
    public ResponseEntity<List<Article>> getArticlesByReadType(@PathVariable String readType) {
        log.info("GET /api/articles/readType/{}", readType);
        
        List<Article> articles = articleService.getArticlesByReadType(readType);
        return ResponseEntity.ok(articles);
    }
    
    /**
     * GET /api/articles/author/{author} - Get articles by author
     */
    @GetMapping("/author/{author}")
    public ResponseEntity<List<Article>> getArticlesByAuthor(@PathVariable String author) {
        log.info("GET /api/articles/author/{}", author);
        
        List<Article> articles = articleService.getArticlesByAuthor(author);
        return ResponseEntity.ok(articles);
    }
    
    /**
     * GET /api/articles/search - Search articles by title
     */
    @GetMapping("/search")
    public ResponseEntity<List<Article>> searchArticles(@RequestParam String title) {
        log.info("GET /api/articles/search?title={}", title);
        
        List<Article> articles = articleService.searchArticlesByTitle(title);
        return ResponseEntity.ok(articles);
    }
    
    /**
     * GET /api/articles/recent - Get recent articles
     */
    @GetMapping("/recent")
    public ResponseEntity<List<Article>> getRecentArticles(
            @RequestParam(required = false) Integer limit) {
        log.info("GET /api/articles/recent?limit={}", limit);
        
        List<Article> articles = articleService.getRecentArticles(limit);
        return ResponseEntity.ok(articles);
    }
    
    /**
     * GET /api/articles/popular - Get popular articles
     */
    @GetMapping("/popular")
    public ResponseEntity<List<Article>> getPopularArticles() {
        log.info("GET /api/articles/popular");
        
        List<Article> articles = articleService.getPopularArticles();
        return ResponseEntity.ok(articles);
    }
    
    /**
     * POST /api/articles - Create a new article
     */
    @PostMapping
    public ResponseEntity<Article> createArticle(@Valid @RequestBody Article article) {
        log.info("POST /api/articles - Creating article: {}", article.getTitle());
        
        Article createdArticle = articleService.createArticle(article);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdArticle);
    }
    
    /**
     * PUT /api/articles/{id} - Update an article
     */
    @PutMapping("/{id}")
    public ResponseEntity<Article> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody Article article) {
        log.info("PUT /api/articles/{} - Updating article", id);
        
        return articleService.updateArticle(id, article)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * DELETE /api/articles/{id} - Delete an article
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteArticle(@PathVariable Long id) {
        log.info("DELETE /api/articles/{}", id);
        
        boolean deleted = articleService.deleteArticle(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
    
    /**
     * POST /api/articles/{id}/view - Increment view count
     */
    @PostMapping("/{id}/view")
    public ResponseEntity<Void> incrementViewCount(@PathVariable Long id) {
        log.info("POST /api/articles/{}/view - Incrementing view count", id);
        
        articleService.incrementViewCount(id);
        return ResponseEntity.ok().build();
    }
}
