package edu.depaul.se331.chatbot.controller;

import edu.depaul.se331.chatbot.model.ReviewResponse;
import edu.depaul.se331.chatbot.service.ReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/review")
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

  
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ReviewResponse> review(
            @RequestParam("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ReviewResponse.error("unknown", "Uploaded file is empty."));
        }

        String filename = file.getOriginalFilename() != null
                ? file.getOriginalFilename() : "unknown.java";

        if (!filename.endsWith(".java")) {
            return ResponseEntity.badRequest()
                    .body(ReviewResponse.error(filename,
                            "Only .java files are supported."));
        }


        String sourceCode;
        try {
            sourceCode = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(ReviewResponse.error(filename,
                            "Failed to read file: " + e.getMessage()));
        }


        ReviewResponse response = reviewService.review(filename, sourceCode);
        return ResponseEntity.ok(response);
    }
}