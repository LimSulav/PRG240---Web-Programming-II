package com.example.model;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.*;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FoodReview Model Validation Tests")
class FoodReviewValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private FoodReview validReview() {
        FoodReview r = new FoodReview();
        r.setUserId(1L);
        r.setReviewerName("Test User");
        r.setFoodName("Chicken Momo");
        r.setLocation("Thamel, Kathmandu");
        r.setRating(5);
        r.setReviewText("Absolutely delicious momos with great chutney!");
        return r;
    }

    @Test
    @DisplayName("Valid review should have no violations")
    void validReview_shouldHaveNoViolations() {
        assertTrue(validator.validate(validReview()).isEmpty());
    }

    @Test
    @DisplayName("Blank food name should fail validation")
    void blankFoodName_shouldFailValidation() {
        FoodReview r = validReview(); r.setFoodName("");
        assertFalse(validator.validate(r).isEmpty());
    }

    @Test
    @DisplayName("Null food name should fail validation")
    void nullFoodName_shouldFailValidation() {
        FoodReview r = validReview(); r.setFoodName(null);
        assertFalse(validator.validate(r).isEmpty());
    }

    @Test
    @DisplayName("Blank location should fail validation")
    void blankLocation_shouldFailValidation() {
        FoodReview r = validReview(); r.setLocation("");
        assertFalse(validator.validate(r).isEmpty());
    }

    @Test
    @DisplayName("Rating below 1 should fail validation")
    void ratingBelowOne_shouldFailValidation() {
        FoodReview r = validReview(); r.setRating(0);
        Set<ConstraintViolation<FoodReview>> v = validator.validate(r);
        assertTrue(v.stream().anyMatch(cv -> cv.getPropertyPath().toString().equals("rating")));
    }

    @Test
    @DisplayName("Rating above 5 should fail validation")
    void ratingAboveFive_shouldFailValidation() {
        FoodReview r = validReview(); r.setRating(6);
        Set<ConstraintViolation<FoodReview>> v = validator.validate(r);
        assertTrue(v.stream().anyMatch(cv -> cv.getPropertyPath().toString().equals("rating")));
    }

    @Test
    @DisplayName("Rating of 1 should be valid")
    void ratingOfOne_shouldBeValid() {
        FoodReview r = validReview(); r.setRating(1);
        assertTrue(validator.validate(r).isEmpty());
    }

    @Test
    @DisplayName("Rating of 5 should be valid")
    void ratingOfFive_shouldBeValid() {
        FoodReview r = validReview(); r.setRating(5);
        assertTrue(validator.validate(r).isEmpty());
    }

    @Test
    @DisplayName("Blank review text should fail validation")
    void blankReviewText_shouldFailValidation() {
        FoodReview r = validReview(); r.setReviewText("");
        assertFalse(validator.validate(r).isEmpty());
    }

    @Test
    @DisplayName("isEditable should return true for new review")
    void newReview_shouldBeEditable() {
        FoodReview r = validReview();
        r.setCreatedAt(java.time.LocalDateTime.now());
        assertTrue(r.isEditable());
    }

    @Test
    @DisplayName("isEditable should return false for review older than 24 hours")
    void oldReview_shouldNotBeEditable() {
        FoodReview r = validReview();
        r.setCreatedAt(java.time.LocalDateTime.now().minusHours(25));
        assertFalse(r.isEditable());
    }
}
