package com.controller;

import com.Service.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping("/info/{id}")
    public Result getProductInfo(@PathVariable long id) throws JsonProcessingException {
        return productService.getInfo(id);
    }
}
