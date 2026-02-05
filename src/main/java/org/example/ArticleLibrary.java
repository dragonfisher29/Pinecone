package org.example;

import java.util.ArrayList;
import java.util.List;

public class ArticleLibrary {
    public static List<Article> getAllArticles() {
        List<Article> articles = new ArrayList<>();

        articles.add(new Article(
                "Chlamydia: The basics",
                "Short Read",
                "Simple info on chlamydia: symptoms, testing, and treatment.",
                """
                        Chlamydia is a common sexually transmitted infection (STI). It is caused by bacteria.
                        
                        Many people with chlamydia do not have symptoms. That is why testing matters.
                        
                        Testing is usually a urine sample or a swab. Treatment is antibiotics.
                        
                        Fun fact:
                        Most people who test positive feel completely normal.
                        """,
                "Dr. Jane Smith",
                "January 15, 2026"
        ));

        articles.add(new Article(
                "HIV: Testing and prevention",
                "Long Read",
                "Clear facts about HIV, how testing works, and how to reduce risk.",
                """
                        HIV is a virus that affects the immune system.
                        
                        HIV is not spread by hugging, sharing food, or using the same toilet.
                        It spreads through certain body fluids, like blood and sexual fluids.
                        
                        Testing is the only way to know your status. Modern treatment helps people live long, healthy lives.
                        
                        Fun fact:
                        With effective treatment, the virus can become undetectable.
                        """,
                "Dr. John Doe",
                "January 20, 2026"
        ));

        return articles;
    }
}
