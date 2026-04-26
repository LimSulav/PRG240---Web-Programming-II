package com.example.dao;

import com.example.model.FoodReview;
import java.util.List;

public interface FoodReviewDAO {
    FoodReview save(FoodReview review);
    FoodReview findById(Long id);
    List<FoodReview> findAll(String sort);
    List<FoodReview> findByUserId(Long userId);
    FoodReview update(Long id, FoodReview review);
    boolean delete(Long id);
}
