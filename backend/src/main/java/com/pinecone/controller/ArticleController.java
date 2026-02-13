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
}
