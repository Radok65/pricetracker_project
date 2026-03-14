package dev.pavel.kursovaya.controller;

import dev.pavel.kursovaya.dto.ReviewDTO;
import dev.pavel.kursovaya.service.ReviewService;
import dev.pavel.kursovaya.entity.Review;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping("/{productId}")
    public ResponseEntity<?> createReview(@PathVariable String productId, @RequestBody ReviewDTO reviewDto){
        try {
            reviewDto.setProductId(productId);
            Review createdReview = reviewService.createReview(reviewDto /*, userId */);
            return new ResponseEntity<>(createdReview, HttpStatus.CREATED);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Неверный формат ID продукта: " + productId, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Не удалось создать отзыв: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @GetMapping("/{productId}")
    public ResponseEntity<?> getReviewsByProductId(@PathVariable String productId) {
        try {
            ObjectId productObjectId = new ObjectId(productId);
            List<Review> reviews = reviewService.getReviewsByProductId(productObjectId);
            return new ResponseEntity<>(reviews, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>("Неверный формат ID продукта: " + productId, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>("Ошибка при получении отзывов: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}