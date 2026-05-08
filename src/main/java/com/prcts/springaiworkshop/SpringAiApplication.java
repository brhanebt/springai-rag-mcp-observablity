package com.prcts.springaiworkshop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.ai.model.ollama.autoconfigure.OllamaChatAutoConfiguration;
//import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

@SpringBootApplication
//@EnableAutoConfiguration(exclude = {OllamaChatAutoConfiguration.class})
// when using api chat client as a model and ollama as embedding
public class SpringAiApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringAiApplication.class, args);
	}
}
