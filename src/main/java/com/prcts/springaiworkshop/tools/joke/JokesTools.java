package com.prcts.springaiworkshop.tools.joke;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kong.unirest.core.Unirest;
import lombok.NonNull;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.List;

public class JokesTools {

    private static final String BASE_URL = "https://api.freeapi.app/api/v1/public/randomjokes";
    private final ObjectMapper mapper = new ObjectMapper();

    @Tool(description = """
            Fetch a list of random jokes. Optionally filter by query keyword (e.g. 'science', 'programming').
            Returns up to the specified limit of jokes with their id, categories, and content.
            """)
    public List<Joke> getJokes(
            @ToolParam(description = "Search query to filter jokes e.g. science, programming. Use empty string for no filter") String query,
            @ToolParam(description = "Number of jokes to fetch, max 10") int limit,
            @ToolParam(description = "Page number, starting from 1") int page) {
        try {
            var request = Unirest.get(BASE_URL)
                    .header("accept", "application/json")
                    .queryString("limit", limit)
                    .queryString("page", page)
                    .queryString("inc", "categories,id,content");

            if (!query.isBlank()) {
                request.queryString("query", query);
            }

            String body = request.asString().getBody();
            JsonNode root = mapper.readTree(body);
            JsonNode items = root.path("data").path("data");

            List<Joke> jokes = new ArrayList<>();
            for (JsonNode item : items) {
                List<String> categories = new ArrayList<>();
                item.path("categories").forEach(c -> categories.add(c.asText()));
                jokes.add(new Joke(item.path("id").asInt(), categories, item.path("content").asText()));
            }
            return jokes;
        } catch (Exception e) {
            return List.of();
        }
    }

    @Tool(description = "Fetch a single joke by its numeric ID")
    public Joke getJokeById(@ToolParam(description = "The numeric joke ID") int id) {
        try {
            String body = Unirest.get(BASE_URL + "/" + id)
                    .header("accept", "application/json")
                    .asString().getBody();
            return getJoke(body);
        } catch (Exception e) {
            return null;
        }
    }

    @Tool(description = "Fetch a completely random joke")
    public Joke getRandomJoke() {
        try {
            String body = Unirest.get(BASE_URL + "/joke/random")
                    .header("accept", "application/json")
                    .asString().getBody();
            return getJoke(body);
        } catch (Exception e) {
            return null;
        }
    }

    @NonNull
    private Joke getJoke(String body) throws JsonProcessingException {
        JsonNode item = mapper.readTree(body).path("data");
        List<String> categories = new ArrayList<>();
        item.path("categories").forEach(c -> categories.add(c.asText()));
        return new Joke(item.path("id").asInt(), categories, item.path("content").asText());
    }
}
