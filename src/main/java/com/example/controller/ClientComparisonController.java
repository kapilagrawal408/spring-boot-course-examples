package com.example.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.dto.PostDTO;
import com.example.service.ClientComparisonDemoService;
import com.example.service.WebClientCrudDemoService;

import lombok.AllArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@AllArgsConstructor
@RestController
@RequestMapping("/api/comparison")
public class ClientComparisonController {

    private final ClientComparisonDemoService demoService;
    private final WebClientCrudDemoService postService;

    @GetMapping("/blocking")
    public ResponseEntity<String> getBlockingDemo() {
        // This HTTP request will hang for ~6 seconds
        String result = demoService.runRestClientDemo();
        return ResponseEntity.ok(result);
    }
    
    //GET http://localhost:8080/api/comparison/blocking
    //OUTPUT
    //RestClient (Blocking) finished 3 requests in 9.544 seconds

    @GetMapping("/non-blocking")
    public ResponseEntity<String> getNonBlockingDemo() {
        // This HTTP request will complete in ~2 seconds
        String result = demoService.runWebClientDemo();
        return ResponseEntity.ok(result);
    }
    
    //GET http://localhost:8080/api/comparison/non-blocking
    //OUTPUT
    //WebClient (Non-Blocking) finished 3 requests in 4.559 seconds
    
    @GetMapping
    public Mono<ResponseEntity<List<PostDTO>>> getAllPosts() {
        return postService.getAllPosts()
                .collectList()
                .map(posts -> ResponseEntity.ok(posts));
        
        //collectList() does not block. It returns a Mono that emits once the upstream completes. 
        //The Tomcat thread is released while waiting, exactly like the GET-by-id case.
    }
    
    //GET http://localhost:8080/api/comparison
    //OUTPUT
	//[
	// {
	//   "id": 1,
	//   "userId": 1,
	//   "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
	//   "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum\nreprehenderit molestiae ut ut quas totam\nnostrum rerum est autem sunt rem eveniet architecto"
	// },
	//     ...
	//]
    
    @GetMapping("/{id}")
    public Mono<ResponseEntity<PostDTO>> getPostById(@PathVariable("id") Integer id) {
        return postService.getPostById(id)
                .map(post -> ResponseEntity.ok(post));
    }
    
    //GET http://localhost:8080/api/comparison/1
    //OUTPUT
	//{
	//    "id": 1,
	//    "userId": 1,
	//    "title": "sunt aut facere repellat provident occaecati excepturi optio reprehenderit",
	//    "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum\nreprehenderit molestiae ut ut quas totam\nnostrum rerum est autem sunt rem eveniet architecto"
	//}
    
    //GET http://localhost:8080/api/comparison/999
    //OUTPUT
	//{
	//    "detail": "Post with ID 999 was not found on the external server.",
	//    "instance": "/api/comparison/999",
	//    "status": 404,
	//    "title": "Resource Not Found"
	//}
    
    @PostMapping
    public Mono<ResponseEntity<PostDTO>> createPost(@RequestBody PostDTO newPost) {
        return postService.createPost(newPost)
                .map(created -> ResponseEntity.status(HttpStatus.CREATED).body(created));
    }
    
    //POST http://localhost:8080/api/comparison
	//{
	//	"userId": 1,
	//  "title": "Spring Boot Training Notes",
	//  "body": "Created via WebClient."
	//}
    
    //OUTPUT
	//{
	//  "id": 101,
	//  "userId": 1,
	//  "title": "Spring Boot Training Notes",
	//  "body": "Created via WebClient."
	//}
    
    @PutMapping("/{id}")
    public Mono<ResponseEntity<PostDTO>> updatePost(@PathVariable("id") Integer id,
                                                    @RequestBody PostDTO updatedPost) {
        return postService.updatePost(id, updatedPost)
                .map(updated -> ResponseEntity.ok(updated));
    }
    
    //PUT http://localhost:8080/api/comparison/1
	//{
	//  "userId": 1,
	//  "title": "Updated Title",
	//  "body": "Updated body."
	//}
    
    //OUTPUT
	//{
	//    "id": 1,
	//    "userId": 1,
	//    "title": "Updated Title",
	//    "body": "Updated body."
	//}
    
    @PatchMapping("/{id}/title")
    public Mono<ResponseEntity<PostDTO>> patchPostTitle(@PathVariable("id") Integer id,
                                                        @RequestParam String title) {
        return postService.patchPostTitle(id, title)
                .map(updated -> ResponseEntity.ok(updated));
    }
    
    //PATCH http://localhost:8080/api/comparison/1/title?title=Patched+Title
    //OUTPUT
	//{
	//    "id": 1,
	//    "userId": 1,
	//    "title": "Patched Title",
	//    "body": "quia et suscipit\nsuscipit recusandae consequuntur expedita et cum\nreprehenderit molestiae ut ut quas totam\nnostrum rerum est autem sunt rem eveniet architecto"
	//}

    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Void>> deletePost(@PathVariable("id") Integer id) {
        return postService.deletePost(id)
                .then(Mono.just(ResponseEntity.noContent().build()));
    }
    
    //DELETE http://localhost:8080/api/comparison/1
    //OUTPUT status 204 (No Content)
}