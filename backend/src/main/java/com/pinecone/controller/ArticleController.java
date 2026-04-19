package com.pinecone.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinecone.entity.Article;
import com.pinecone.service.ArticleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ArticleController {

    private final ArticleService articleService;
    private final ObjectMapper objectMapper;

    @GetMapping
    public ResponseEntity<List<Article>> getAllArticles(
            @RequestParam(required = false) Boolean publishedOnly) {
        log.info("GET /api/articles - publishedOnly: {}", publishedOnly);
        List<Article> articles = Boolean.TRUE.equals(publishedOnly)
                ? articleService.getPublishedArticles()
                : articleService.getAllArticles();
        return ResponseEntity.ok(articles);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Article> createArticle(@Valid @RequestBody Article article) {
        log.info("POST /api/articles (JSON) - Creating article: {}", article.getTitle());
        return ResponseEntity.status(HttpStatus.CREATED).body(articleService.createArticle(article));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Article> createArticleWithImage(
            @RequestPart("article") String articleJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        try {
            Article article = objectMapper.readValue(articleJson, Article.class);
            log.info("POST /api/articles (multipart) - Creating article: {}", article.getTitle());
            if (image != null && !image.isEmpty()) {
                article.setImagePath(articleService.saveImage(image));
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(articleService.createArticle(article));
        } catch (IllegalArgumentException e) {
            log.warn("Invalid image upload for create: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Failed to create article with image", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Article> updateArticle(
            @PathVariable Long id,
            @Valid @RequestBody Article article) {
        log.info("PUT /api/articles/{} - Updating article", id);
        return articleService.updateArticle(id, article)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Article> updateArticleWithImage(
            @PathVariable Long id,
            @RequestPart("article") String articleJson,
            @RequestPart(value = "image", required = false) MultipartFile image) {
        try {
            Article article = objectMapper.readValue(articleJson, Article.class);
            log.info("PUT /api/articles/{} (multipart) - Updating article", id);
            if (image != null && !image.isEmpty()) {
                article.setImagePath(articleService.saveImage(image));
            }
            return articleService.updateArticle(id, article)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid image upload for update {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Failed to update article with image", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PatchMapping(value = "/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Article> updateArticleImage(
            @PathVariable Long id,
            @RequestPart("image") MultipartFile image) {
        try {
            log.info("PATCH /api/articles/{}/image - Updating image", id);
            return articleService.updateArticleImage(id, image)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid image upload for article {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Failed to update image for article {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
