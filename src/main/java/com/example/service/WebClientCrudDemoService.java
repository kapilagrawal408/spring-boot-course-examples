package com.example.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.dto.PostDTO;
import com.example.exception.NoPostFoundException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class WebClientCrudDemoService {
	private final WebClient webClient;
	
	public WebClientCrudDemoService(WebClient.Builder builder, @Value("${jsonplaceholder.url}") String jsonPlaceHolderUrl) {
        // Using JSONPlaceholder for standard CRUD testing
        this.webClient = builder.baseUrl(jsonPlaceHolderUrl).build();
    }

	public Flux<PostDTO> getAllPosts() {
        return webClient.get()
	        .uri("/posts")
	        .retrieve()
	        .bodyToFlux(PostDTO.class);
    }
	
	public Mono<PostDTO> getPostById(int id) {
        return webClient.get()
            .uri("/posts/{id}", id)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, response -> {
        			if(response.statusCode().value() == 404) {
        				return Mono.error(new NoPostFoundException("Post with ID " + id + " was not found on the external server."));
        			}
        			return Mono.error(new RuntimeException("External API Client Error: " + response.statusCode()));
            })
            .bodyToMono(PostDTO.class);
    }
	
	public Mono<PostDTO> createPost(PostDTO newPost) {
        return webClient.post()
            .uri("/posts")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(newPost)
            .retrieve()
            .bodyToMono(PostDTO.class);
    }
	
	public Mono<PostDTO> updatePost(int id, PostDTO updatedPost) {
        return webClient.put()
            .uri("/posts/{id}", id)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(updatedPost)
            .retrieve()
            .bodyToMono(PostDTO.class);
    }
	
	public Mono<PostDTO> patchPostTitle(int id, String newTitle) {
        Map<String, Object> partialUpdate = Map.of("title", newTitle);
        
        return webClient.patch()
            .uri("/posts/{id}", id)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(partialUpdate)
            .retrieve()
            .bodyToMono(PostDTO.class);
    }
	
	public Mono<Void> deletePost(int id) {
        return webClient.delete()
            .uri("/posts/{id}", id)
            .retrieve()
            .toBodilessEntity()
            .then();
    }
}