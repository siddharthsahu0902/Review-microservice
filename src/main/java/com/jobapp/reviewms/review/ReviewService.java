package com.jobapp.reviewms.review;

import com.jobapp.reviewms.review.Review;
import java.util.List;

public interface ReviewService {
    List<Review> getAllReviews(Long companyId);
    boolean addReview(Review review, Long companyId);
    Review getReview(Long reviewId);
    boolean updateReview(Review review, Long reviewId);
    boolean deleteReview(Long reviewId);
}
