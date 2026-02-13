package com.pinecone.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinecone.entity.Article;
import com.pinecone.service.ArticleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ArticleController.class)
class ArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ArticleService articleService;

    private Article testArticle1;
    private Article testArticle2;
    private List<Article> testArticles;
    private List<Article> publishedArticles;

    @BeforeEach
    void setUp() {
        testArticle1 = Article.builder()
                .id(1L)
                .title("Understanding Sexual Health")
                .readType("Educational")
                .shortDescription("A comprehensive guide to sexual health")
                .fullContent("Full content of the article...")
                .author("Dr. Smith")
                .published(true)
                .publishedAt(LocalDateTime.now().minusDays(5))
                .viewCount(100)
                .createdAt(LocalDateTime.now().minusDays(10))
                .updatedAt(LocalDateTime.now().minusDays(5))
                .build();

        testArticle2 = Article.builder()
                .id(2L)
                .title("STI Prevention Methods")
                .readType("Quick Read")
                .shortDescription("Quick tips for STI prevention")
                .fullContent("Full content about prevention...")
                .author("Dr. Johnson")
                .published(true)
                .publishedAt(LocalDateTime.now().minusDays(2))
                .viewCount(50)
                .createdAt(LocalDateTime.now().minusDays(7))
                .updatedAt(LocalDateTime.now().minusDays(2))
                .build();

        Article unpublishedArticle = Article.builder()
                .id(3L)
                .title("Draft Article")
                .readType("Educational")
                .shortDescription("This is a draft")
                .fullContent("Draft content...")
                .author("Dr. Brown")
                .published(false)
                .viewCount(0)
                .createdAt(LocalDateTime.now().minusDays(1))
                .updatedAt(LocalDateTime.now().minusDays(1))
                .build();

        testArticles = Arrays.asList(testArticle1, testArticle2, unpublishedArticle);
        publishedArticles = Arrays.asList(testArticle1, testArticle2);
    }

    @Test
    void testGetAllArticles_WithoutFilter_ShouldReturnAllArticles() throws Exception {
        when(articleService.getAllArticles()).thenReturn(testArticles);

        mockMvc.perform(get("/api/articles")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].title").value("Understanding Sexual Health"))
                .andExpect(jsonPath("$[1].title").value("STI Prevention Methods"))
                .andExpect(jsonPath("$[2].title").value("Draft Article"));

        verify(articleService, times(1)).getAllArticles();
        verify(articleService, never()).getPublishedArticles();
    }

    @Test
    void testGetAllArticles_WithPublishedOnlyTrue_ShouldReturnOnlyPublishedArticles() throws Exception {
        when(articleService.getPublishedArticles()).thenReturn(publishedArticles);

        mockMvc.perform(get("/api/articles")
                .param("publishedOnly", "true")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].published").value(true))
                .andExpect(jsonPath("$[1].published").value(true));

        verify(articleService, times(1)).getPublishedArticles();
        verify(articleService, never()).getAllArticles();
    }

    @Test
    void testGetAllArticles_WithPublishedOnlyFalse_ShouldReturnAllArticles() throws Exception {
        when(articleService.getAllArticles()).thenReturn(testArticles);

        mockMvc.perform(get("/api/articles")
                .param("publishedOnly", "false")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        verify(articleService, times(1)).getAllArticles();
    }

    @Test
    void testCreateArticle_WithValidData_ShouldReturnCreatedArticle() throws Exception {
        Article newArticle = Article.builder()
                .title("New Article")
                .readType("Quick Read")
                .shortDescription("A new article")
                .fullContent("Full content here...")
                .author("Dr. Adams")
                .published(true)
                .build();

        Article createdArticle = Article.builder()
                .id(4L)
                .title("New Article")
                .readType("Quick Read")
                .shortDescription("A new article")
                .fullContent("Full content here...")
                .author("Dr. Adams")
                .published(true)
                .publishedAt(LocalDateTime.now())
                .viewCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(articleService.createArticle(any(Article.class))).thenReturn(createdArticle);

        mockMvc.perform(post("/api/articles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newArticle)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.title").value("New Article"))
                .andExpect(jsonPath("$.author").value("Dr. Adams"))
                .andExpect(jsonPath("$.published").value(true));

        verify(articleService, times(1)).createArticle(any(Article.class));
    }

    @Test
    void testUpdateArticle_WhenArticleExists_ShouldReturnUpdatedArticle() throws Exception {
        Article updatedData = Article.builder()
                .title("Updated Understanding Sexual Health")
                .readType("Educational")
                .shortDescription("Updated comprehensive guide")
                .fullContent("Updated full content...")
                .author("Dr. Smith")
                .published(true)
                .build();

        Article updatedArticle = Article.builder()
                .id(1L)
                .title("Updated Understanding Sexual Health")
                .readType("Educational")
                .shortDescription("Updated comprehensive guide")
                .fullContent("Updated full content...")
                .author("Dr. Smith")
                .published(true)
                .publishedAt(testArticle1.getPublishedAt())
                .viewCount(100)
                .createdAt(testArticle1.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        when(articleService.updateArticle(eq(1L), any(Article.class))).thenReturn(Optional.of(updatedArticle));

        mockMvc.perform(put("/api/articles/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Updated Understanding Sexual Health"))
                .andExpect(jsonPath("$.shortDescription").value("Updated comprehensive guide"));

        verify(articleService, times(1)).updateArticle(eq(1L), any(Article.class));
    }

    @Test
    void testUpdateArticle_WhenArticleNotExists_ShouldReturn404() throws Exception {
        Article updatedData = Article.builder()
                .title("Non-existent Article")
                .readType("Educational")
                .shortDescription("This article doesn't exist")
                .fullContent("Content...")
                .author("Unknown")
                .published(true)
                .build();

        when(articleService.updateArticle(eq(999L), any(Article.class))).thenReturn(Optional.empty());

        mockMvc.perform(put("/api/articles/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedData)))
                .andExpect(status().isNotFound());

        verify(articleService, times(1)).updateArticle(eq(999L), any(Article.class));
    }

    @Test
    void testCreateArticle_ChecksViewCountDefault() throws Exception {
        Article newArticle = Article.builder()
                .title("Article with Default View Count")
                .readType("Educational")
                .shortDescription("Testing default view count")
                .fullContent("Content...")
                .author("Dr. Test")
                .published(true)
                .build();

        Article createdArticle = Article.builder()
                .id(5L)
                .title("Article with Default View Count")
                .readType("Educational")
                .shortDescription("Testing default view count")
                .fullContent("Content...")
                .author("Dr. Test")
                .published(true)
                .viewCount(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(articleService.createArticle(any(Article.class))).thenReturn(createdArticle);

        mockMvc.perform(post("/api/articles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(newArticle)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.viewCount").value(0));

        verify(articleService, times(1)).createArticle(any(Article.class));
    }
}
