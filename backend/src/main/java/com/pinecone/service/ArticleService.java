package com.pinecone.service;

import com.pinecone.entity.Article;
import com.pinecone.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArticleService {
    
    private final ArticleRepository articleRepository;
    
    /**
     * Get all articles
     */
    @Transactional(readOnly = true)
    public List<Article> getAllArticles() {
        log.debug("Fetching all articles");
        return articleRepository.findAll();
    }
    
    /**
     * Get all published articles
     */
    @Transactional(readOnly = true)
    public List<Article> getPublishedArticles() {
        log.debug("Fetching published articles");
        return articleRepository.findByPublishedTrue();
    }
    
    /**
     * Get article by ID
     */
    @Transactional(readOnly = true)
    public Optional<Article> getArticleById(Long id) {
        log.debug("Fetching article with id: {}", id);
        return articleRepository.findById(id);
    }
    
    /**
     * Get articles by read type
     */
    @Transactional(readOnly = true)
    public List<Article> getArticlesByReadType(String readType) {
        log.debug("Fetching articles with read type: {}", readType);
        return articleRepository.findByReadType(readType);
    }
    
    /**
     * Get articles by author
     */
    @Transactional(readOnly = true)
    public List<Article> getArticlesByAuthor(String author) {
        log.debug("Fetching articles by author: {}", author);
        return articleRepository.findByAuthor(author);
    }
    
    /**
     * Search articles by title
     */
    @Transactional(readOnly = true)
    public List<Article> searchArticlesByTitle(String title) {
        log.debug("Searching articles with title containing: {}", title);
        return articleRepository.findByTitleContainingIgnoreCase(title);
    }
    
    /**
     * Get recent articles
     */
    @Transactional(readOnly = true)
    public List<Article> getRecentArticles(Integer limit) {
        log.debug("Fetching recent articles with limit: {}", limit);
        if (limit != null && limit > 0) {
            return articleRepository.findRecentArticlesWithLimit(limit);
        }
        return articleRepository.findRecentArticles();
    }
    
    /**
     * Get popular articles
     */
    @Transactional(readOnly = true)
    public List<Article> getPopularArticles() {
        log.debug("Fetching popular articles");
        return articleRepository.findPopularArticles();
    }
    
    /**
     * Create a new article
     */
    @Transactional
    public Article createArticle(Article article) {
        log.debug("Creating new article: {}", article.getTitle());
        if (article.getPublished() != null && article.getPublished()) {
            article.setPublishedAt(LocalDateTime.now());
        }
        Article savedArticle = articleRepository.save(article);
        log.info("Article created successfully with id: {}", savedArticle.getId());
        return savedArticle;
    }
    
    /**
     * Update an existing article
     */
    @Transactional
    public Optional<Article> updateArticle(Long id, Article articleDetails) {
        log.debug("Updating article with id: {}", id);
        return articleRepository.findById(id)
                .map(existingArticle -> {
                    existingArticle.setTitle(articleDetails.getTitle());
                    existingArticle.setReadType(articleDetails.getReadType());
                    existingArticle.setShortDescription(articleDetails.getShortDescription());
                    existingArticle.setFullContent(articleDetails.getFullContent());
                    existingArticle.setAuthor(articleDetails.getAuthor());
                    
                    // Handle publication status change
                    if (articleDetails.getPublished() != null) {
                        boolean wasUnpublished = !existingArticle.getPublished();
                        existingArticle.setPublished(articleDetails.getPublished());
                        
                        if (wasUnpublished && articleDetails.getPublished()) {
                            existingArticle.setPublishedAt(LocalDateTime.now());
                        }
                    }
                    
                    Article updatedArticle = articleRepository.save(existingArticle);
                    log.info("Article updated successfully with id: {}", id);
                    return updatedArticle;
                });
    }
    
    /**
     * Delete an article
     */
    @Transactional
    public boolean deleteArticle(Long id) {
        log.debug("Deleting article with id: {}", id);
        return articleRepository.findById(id)
                .map(article -> {
                    articleRepository.delete(article);
                    log.info("Article deleted successfully with id: {}", id);
                    return true;
                })
                .orElse(false);
    }
    
    /**
     * Increment view count for an article
     */
    @Transactional
    public void incrementViewCount(Long id) {
        log.debug("Incrementing view count for article with id: {}", id);
        articleRepository.findById(id)
                .ifPresent(article -> {
                    article.setViewCount(article.getViewCount() + 1);
                    articleRepository.save(article);
                });
    }
}
