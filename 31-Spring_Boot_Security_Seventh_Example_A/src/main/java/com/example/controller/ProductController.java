package com.example.controller;

import com.example.model.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final List<Product> products = new ArrayList<>();

    @PostConstruct 
    public void init() {
        products.add(new Product(1L, "Pen", 10.0));
        products.add(new Product(2L, "Book", 50.0));
    }

    @GetMapping
    public List<Product> getAll() {
        return products;
    }

    //We use @ModelAttribute (not @RequestBody) because the POST will be sent as 
    //application/x-www-form-urlencoded, keeping it a simple request.
    @PostMapping
    public Product add(@ModelAttribute Product product) {
        product.setId((long) (products.size() + 1));
        products.add(product);
        return product;
    }
}
