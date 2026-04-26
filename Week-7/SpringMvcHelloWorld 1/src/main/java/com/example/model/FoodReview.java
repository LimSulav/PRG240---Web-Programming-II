package com.example.model;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonFormat;

public class FoodReview {

    private Long id;

    @NotNull(message = "User ID is required")
    private Long userId;

    private String reviewerName;

    @NotBlank(message = "Food name is required")
    @Size(max = 255, message = "Food name must be under 255 characters")
    private String foodName;

    @NotBlank(message = "Location is required")
    @Size(max = 255, message = "Location must be under 255 characters")
    private String location;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    private Integer rating;

    @NotBlank(message = "Review text is required")
    @Size(max = 2000, message = "Review must be under 2000 characters")
    private String reviewText;

    private String imagePath;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private java.time.LocalDateTime createdAt;

    public FoodReview() {}

    public FoodReview(Long userId, String reviewerName, String foodName,
                      String location, Integer rating, String reviewText, String imagePath) {
        this.userId       = userId;
        this.reviewerName = reviewerName;
        this.foodName     = foodName;
        this.location     = location;
        this.rating       = rating;
        this.reviewText   = reviewText;
        this.imagePath    = imagePath;
        this.createdAt    = java.time.LocalDateTime.now();
    }

    public Long getId()                              { return id; }
    public void setId(Long id)                       { this.id = id; }

    public Long getUserId()                          { return userId; }
    public void setUserId(Long userId)               { this.userId = userId; }

    public String getReviewerName()                  { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public String getFoodName()                      { return foodName; }
    public void setFoodName(String foodName)         { this.foodName = foodName; }

    public String getLocation()                      { return location; }
    public void setLocation(String location)         { this.location = location; }

    public Integer getRating()                       { return rating; }
    public void setRating(Integer rating)            { this.rating = rating; }

    public String getReviewText()                    { return reviewText; }
    public void setReviewText(String reviewText)     { this.reviewText = reviewText; }

    public String getImagePath()                     { return imagePath; }
    public void setImagePath(String imagePath)       { this.imagePath = imagePath; }

    public java.time.LocalDateTime getCreatedAt()                         { return createdAt; }
    public void setCreatedAt(java.time.LocalDateTime createdAt)           { this.createdAt = createdAt; }

    // Returns true if the review was posted within the last 24 hours (edit allowed)
    public boolean isEditable() {
        if (createdAt == null) return false;
        return java.time.LocalDateTime.now()
                .isBefore(createdAt.plusHours(24));
    }
}
