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
}
