package com.example.service;

import java.util.List;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;
import org.springframework.util.StopWatch;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;

import lombok.AllArgsConstructor;
import reactor.core.publisher.Flux;

@AllArgsConstructor
@Service
public class ClientComparisonDemoService {
    
    private final RestClient restClient;
    private final WebClient webClient;

    public String runRestClientDemo() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        List<String> responses = IntStream.rangeClosed(1, 3)
                .mapToObj(i -> {
                    return restClient.get().uri("/delay/2").retrieve().body(String.class);
                })
                .toList();

        stopWatch.stop();
        return String.format("RestClient (Blocking) finished %d requests in %.3f seconds", 
                responses.size(), stopWatch.getTotalTimeSeconds());
    }

    public String runWebClientDemo() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        List<String> responses = Flux.range(1, 3)
                .flatMap(i -> {
                    return webClient.get().uri("/delay/2").retrieve().bodyToMono(String.class);
                })
                .collectList()
                .block(); // Blocking strictly for demo timing purposes

        stopWatch.stop();
        return String.format("WebClient (Non-Blocking) finished %d requests in %.3f seconds", 
                responses.size(), stopWatch.getTotalTimeSeconds());
    }
}