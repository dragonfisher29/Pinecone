package com.pinecone.service;

import com.pinecone.entity.Article;
import com.pinecone.repository.ArticleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ArticleService {

    private static final String UPLOAD_DIR = "uploads/articles/";

    private final ArticleRepository articleRepository;

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(Paths.get(UPLOAD_DIR));
    }

    public String saveImage(MultipartFile image) throws IOException {
        String contentType = image.getContentType();
        if (contentType == null || !contentType.matches("image/(jpeg|png|gif|bmp)")) {
            throw new IllegalArgumentException("Unsupported image format. Please upload JPEG, PNG, GIF, or BMP.");
        }
        Path uploadPath = Paths.get(UPLOAD_DIR);
        Files.createDirectories(uploadPath);
        String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
        Path filePath = uploadPath.resolve(filename);
        Files.copy(image.getInputStream(), filePath);
        return "/uploads/articles/" + filename;
    }
    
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
     * Update only the image of an existing article
     */
    @Transactional
    public Optional<Article> updateArticleImage(Long id, MultipartFile image) throws IOException {
        log.debug("Updating image for article with id: {}", id);
        return articleRepository.findById(id)
                .map(existingArticle -> {
                    try {
                        existingArticle.setImagePath(saveImage(image));
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to save image", e);
                    }
                    Article updatedArticle = articleRepository.save(existingArticle);
                    log.info("Article image updated successfully for id: {}", id);
                    return updatedArticle;
                });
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
                    if (articleDetails.getImagePath() != null) {
                        existingArticle.setImagePath(articleDetails.getImagePath());
                    }
                    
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
