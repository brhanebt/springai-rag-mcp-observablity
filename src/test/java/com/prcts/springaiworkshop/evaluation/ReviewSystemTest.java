package com.prcts.springaiworkshop.evaluation;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class ReviewSystemTest {
    @Autowired
    ReviewSystem reviewSystem;

    @Test
    void testPostiveSentiment(){
        Sentiment sentiment = reviewSystem.classifySentiment("This feature is amazing!");
        assertThat(sentiment).isEqualTo(Sentiment.Positive);
    }

    @Test
    void testNegativeSentiment(){
        Sentiment sentiment = reviewSystem.classifySentiment("This feature is terrible!");
        assertThat(sentiment).isEqualTo(Sentiment.Negative);
    }

    @Test
    void testNeutralSentiment(){
        Sentiment sentiment = reviewSystem.classifySentiment("This feature is ok.");
        assertThat(sentiment).isEqualTo(Sentiment.Neutral);
    }



}
