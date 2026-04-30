package com.jobapp.reviewms.review;

import com.jobapp.reviewms.review.messaging.ReviewMessageProducer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.jobapp.reviewms.review.Review;
@RestController
@RequestMapping("/reviews")
public class ReviewController {
    private ReviewService reviewService;
    private ReviewMessageProducer reviewMessageProducer;

    public ReviewController(ReviewService reviewService,  ReviewMessageProducer reviewMessageProducer) {
        this.reviewService = reviewService;
        this.reviewMessageProducer = reviewMessageProducer;
    }

    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews(@RequestParam Long companyId) {
        return new ResponseEntity<>(reviewService.getAllReviews(companyId), HttpStatus.OK);
    }

    @GetMapping("/{reviewId}")
    public ResponseEntity<Review> getReview(@PathVariable Long reviewId) {
        Review review = reviewService.getReview(reviewId);
        if(review == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(review, HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<String> addReview(@RequestBody Review review, @RequestParam Long companyId) {
        try{
            boolean isAdded = reviewService.addReview(review, companyId);
            if(isAdded){
                reviewMessageProducer.sendMessage(review);
                return new ResponseEntity<>("Review added successfully.", HttpStatus.OK);
            }
            return new ResponseEntity<>("Failed to add the review, check if company exists..", HttpStatus.BAD_REQUEST);
        }
        catch(Exception e){
            return new ResponseEntity<>("Could not add the review. Failed with the {error} : {" + e + "}" , HttpStatus.BAD_REQUEST);
        }
    }

    @PutMapping("/{reviewId}")
    public ResponseEntity<String> updateReview(@RequestBody Review review, @PathVariable("reviewId") Long reviewId) {
        boolean isUpdated = reviewService.updateReview(review, reviewId);
        if(isUpdated) return new ResponseEntity<>("Review updated successfully.", HttpStatus.OK);
        return new ResponseEntity<>("Failed to update the review, check if company exists..", HttpStatus.BAD_REQUEST);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<String> deleteReview(@PathVariable("reviewId") Long reviewId) {
        boolean isDeleted = reviewService.deleteReview(reviewId);
        if(isDeleted) return new ResponseEntity<>("Review deleted successfully.", HttpStatus.OK);
        return new ResponseEntity<>("Review deletion Failed.", HttpStatus.BAD_REQUEST);
    }

    @GetMapping("/averageRating")
    public ResponseEntity<Double> getAverageRating(@RequestParam Long companyId) {
        try {
            List<Review> reviewList = reviewService.getAllReviews(companyId);
            return new ResponseEntity<>(reviewList.stream().mapToDouble(Review::getRating).average().orElse(0.0),  HttpStatus.OK);
        } catch (Exception e){
            return new ResponseEntity<Double>(0.0,HttpStatus.BAD_REQUEST);
        }
    }
}
