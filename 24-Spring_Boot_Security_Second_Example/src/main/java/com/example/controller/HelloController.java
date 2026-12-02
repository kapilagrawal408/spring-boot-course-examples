package com.example.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/hello")
public class HelloController {
	@GetMapping("/welcome")
	public ResponseEntity<String> getWelcomeMessage(){
		return ResponseEntity.ok("You are welcomed; Enjoy your time");
	}
	
	//GET http://localhost:8080/api/v1/hello/welcome
	
	@GetMapping("/hi")
	public ResponseEntity<String> getHiMessage(){
		return ResponseEntity.ok("Hi! You are great");
	}
	
	//GET http://localhost:8080/api/v1/hello/hi
	
}
