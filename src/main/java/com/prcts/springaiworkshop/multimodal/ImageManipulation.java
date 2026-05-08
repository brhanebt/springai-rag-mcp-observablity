package com.prcts.springaiworkshop.multimodal;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@RestController
@RequestMapping("/image")
public class ImageManipulation {

    private final ChatClient chatClient;

    @Value("classpath:/images/*")
    private Resource[] images;

    public ImageManipulation(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/describe-groups")
    public String describeGroups() {
        List<Resource> individuals = Arrays.stream(images)
                .filter(r -> !Objects.requireNonNull(r.getFilename()).startsWith("group"))
                .toList();

        List<Resource> groups = Arrays.stream(images)
                .filter(r -> Objects.requireNonNull(r.getFilename()).startsWith("group"))
                .toList();

        String individualLabels = individuals.stream()
                .map(r -> "- " + Objects.requireNonNull(r.getFilename()).replaceAll("\\d+\\..*$", ""))
                .distinct()
                .reduce("", (a, b) -> a + "\n" + b);

        String prompt = """
                The first %d images are reference photos, if there are any. Their names are: %s
                
                The remaining %d images are group photos.
                For each group photo, describe:
                1. Who is in it (use their names from the reference images, no numbers)
                2. Their arrangement (who is standing where)
                3. Short description
                """.formatted(individuals.size(), individualLabels, groups.size());

        Media[] allMedia = Stream.concat(individuals.stream(), groups.stream())
                .map(r -> new Media(MimeTypeUtils.IMAGE_JPEG, r))
                .toArray(Media[]::new);

        return chatClient.prompt()
                .messages(UserMessage.builder()
                        .text(prompt)
                        .media(allMedia)
                        .build())
                .call()
                .content();
    }
}
