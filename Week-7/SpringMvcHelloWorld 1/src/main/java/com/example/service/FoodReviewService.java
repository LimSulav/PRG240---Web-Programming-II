package com.example.service;

import com.example.dao.FoodReviewDAO;
import com.example.model.FoodReview;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FoodReviewService {

    @Autowired
    private FoodReviewDAO foodReviewDAO;

    public FoodReview addReview(Long userId, String reviewerName, String foodName,
                                 String location, int rating, String reviewText, String imagePath) {
        FoodReview review = new FoodReview(userId, reviewerName, foodName,
                location, rating, reviewText, imagePath);
        review.setCreatedAt(LocalDateTime.now());
        return foodReviewDAO.save(review);
    }

    public List<FoodReview> getAllReviews(String sort) {
        return foodReviewDAO.findAll(sort);
    }

    public FoodReview getReviewById(Long id) {
        return foodReviewDAO.findById(id);
    }

    public List<FoodReview> getReviewsByUser(Long userId) {
        return foodReviewDAO.findByUserId(userId);
    }

    public FoodReview updateReview(Long id, FoodReview review) {
        FoodReview existing = foodReviewDAO.findById(id);
        if (existing == null) return null;
        // Enforce 24-hour edit window
        if (!existing.isEditable()) return null;
        return foodReviewDAO.update(id, review);
    }

    public boolean deleteReview(Long id, Long requestingUserId) {
        FoodReview existing = foodReviewDAO.findById(id);
        if (existing == null) return false;
        // Only the owner can delete
        if (!existing.getUserId().equals(requestingUserId)) return false;
        return foodReviewDAO.delete(id);
    }

    public boolean deleteReviewAdmin(Long id) {
        return foodReviewDAO.delete(id);
    }
}
