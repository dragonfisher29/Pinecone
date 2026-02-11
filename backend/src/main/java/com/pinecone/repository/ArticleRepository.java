package com.pinecone.repository;

import com.pinecone.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {
    
    /**
     * Find articles by read type
     */
    List<Article> findByReadType(String readType);
    
    /**
     * Find articles by author
     */
    List<Article> findByAuthor(String author);
    
    /**
     * Find published articles
     */
    List<Article> findByPublishedTrue();
    
    /**
     * Find articles by title containing (case insensitive)
     */
    List<Article> findByTitleContainingIgnoreCase(String title);
    
    /**
     * Find recent articles ordered by creation date
     */
    @Query("SELECT a FROM Article a WHERE a.published = true ORDER BY a.createdAt DESC")
    List<Article> findRecentArticles();
    
    /**
     * Find recent articles with limit
     */
    @Query(value = "SELECT * FROM articles WHERE published = true ORDER BY created_at DESC LIMIT :limit", nativeQuery = true)
    List<Article> findRecentArticlesWithLimit(@Param("limit") int limit);
    
    /**
     * Find popular articles by view count
     */
    @Query("SELECT a FROM Article a WHERE a.published = true ORDER BY a.viewCount DESC")
    List<Article> findPopularArticles();
}
