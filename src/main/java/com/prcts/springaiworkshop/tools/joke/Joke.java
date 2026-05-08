package com.prcts.springaiworkshop.tools.joke;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Joke(
        int id,
        List<String> categories,
        String content
) {}
