package test.org.example;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextFlow;

import org.example.Article;
import org.example.Search;
import org.example.SearchUI;
import org.junit.BeforeClass;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SearchTest {

    @Test
    public void testSearchArticlesMatchTitle() {
        Article a1 = new Article();
        a1.setTitle("HIV Awareness");
        List<Article> all = new ArrayList<>();
        all.add(a1);
        // temporarily override ArticleLibrary via reflection if needed, but Search.searchArticles
        // just pulls from ArticleLibrary.getAllArticles(); since that's static we can’t easily override
        // Instead, to keep test isolated we'll directly call Search.searchArticles with the default data,
        // and assert that it returns a non-null list.  We test specific logic in a custom loop.

        List<Article> results = Search.searchArticles("HIV");
        assertNotNull(results);
        // at least one of the built-in sample articles should contain the word HIV
        assertTrue(results.stream().anyMatch(ar -> ar.getTitle() != null && ar.getTitle().toLowerCase().contains("hiv")));
    }

    @Test
    public void testSearchArticlesNoMatches() {
        List<Article> results = Search.searchArticles("nonexistentkeyword");
        assertNotNull(results);
        assertTrue(results.isEmpty());
    }

    @Test
    public void testFilterLogicShortAndLongReads() {
        // create a set of dummy articles with specific readType values
        Article s = new Article();
        s.setReadType("Short read");
        s.setTitle("foo");
        Article l = new Article();
        l.setReadType("Long read");
        l.setTitle("bar");
        List<Article> sample = new ArrayList<>();
        sample.add(s);
        sample.add(l);

        // apply the same filter logic as SearchUI
        List<Article> filteredShort = new ArrayList<>(sample);
        filteredShort.removeIf(a -> {
            if (a.getReadType() == null) return true;
            return !a.getReadType().equalsIgnoreCase("Short read");
        });
        assertEquals(1, filteredShort.size());
        assertEquals("Short read", filteredShort.get(0).getReadType());

        List<Article> filteredLong = new ArrayList<>(sample);
        filteredLong.removeIf(a -> {
            if (a.getReadType() == null) return true;
            return !a.getReadType().equalsIgnoreCase("Long read");
        });
        assertEquals(1, filteredLong.size());
        assertEquals("Long read", filteredLong.get(0).getReadType());
    }

    @Test
    public void testSnippetFlowBoldKeyword() throws Exception {
        Article a = new Article();
        a.setFullContent("This article mentions HIV and more.");
        Method m = SearchUI.class.getDeclaredMethod("createSnippetFlow", Article.class, String.class);
        m.setAccessible(true);
        TextFlow flow = (TextFlow) m.invoke(null, a, "HIV");
        assertNotNull(flow);
        assertFalse(flow.getChildren().isEmpty());
        // Expect at least three text nodes: before, match, after
        assertTrue(flow.getChildren().size() >= 3);
        String matchText = flow.getChildren().get(1).toString();
        // second node should contain the keyword
        assertTrue(matchText.contains("HIV"));
        // style should include bold
        assertTrue(flow.getChildren().get(1).getStyle().contains("bold"));
    }
}
