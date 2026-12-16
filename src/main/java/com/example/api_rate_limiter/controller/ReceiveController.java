package com.example.api_rate_limiter.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.api_rate_limiter.dto.ReceiveResponse;

@RestController
@RequestMapping("/api/test")
public class ReceiveController {
    @GetMapping
    public ResponseEntity<ReceiveResponse> getMessage() {
        return new ResponseEntity<>(new ReceiveResponse("I have received your GET request!"), HttpStatus.OK);
    }
}
