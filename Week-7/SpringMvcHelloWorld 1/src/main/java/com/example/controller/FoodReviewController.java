package com.example.controller;

import com.example.model.FoodReview;
import com.example.model.User;
import com.example.security.JwtUtil;
import com.example.service.FoodReviewService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles all Food Review pages and REST API endpoints.
 *
 * IMAGE STORAGE EXPLAINED:
 *   Images are saved to: [tomcat]/webapps/SpringMvcHelloWorld/uploads/
 *   This is inside the deployed webapp so Spring can serve them.
 *   The path is resolved using ServletContext.getRealPath() which always
 *   returns the correct absolute path regardless of OS or working directory.
 *
 *   To view uploaded images on your machine, open:
 *   [project folder]/apache-tomcat-10.1.52/webapps/SpringMvcHelloWorld/uploads/
 *
 *   Images are served at:
 *   http://localhost:8080/SpringMvcHelloWorld/uploads/[filename]
 */
@Controller
public class FoodReviewController {

    @Autowired
    private FoodReviewService foodReviewService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ServletContext servletContext;

    // ===================== JSP UI =====================

    @GetMapping("/reviews")
    public String showReviews(
            @RequestParam(value = "sort", defaultValue = "newest") String sort,
            Model model) {
        model.addAttribute("reviews", foodReviewService.getAllReviews(sort));
        model.addAttribute("sort", sort);
        return "reviews";
    }

    @GetMapping("/reviews/add")
    public String showAddReview(HttpSession session) {
        if (session.getAttribute("loggedInUser") == null) {
            return "redirect:/login";
        }
        return "addReview";
    }

    @PostMapping("/reviews/add")
    public String submitReview(
            @RequestParam("foodName") String foodName,
            @RequestParam("location") String location,
            @RequestParam("rating") int rating,
            @RequestParam("reviewText") String reviewText,
            @RequestParam(value = "image", required = false) MultipartFile image,
            HttpSession session) {

        User loggedIn = (User) session.getAttribute("loggedInUser");
        if (loggedIn == null) return "redirect:/login";

        String imagePath = null;
        if (image != null && !image.isEmpty()) {
            imagePath = saveImage(image);
        }

        foodReviewService.addReview(
                loggedIn.getId(),
                loggedIn.getFullName(),
                foodName, location, rating, reviewText, imagePath);

        return "redirect:/reviews";
    }

    @GetMapping("/reviews/edit/{id}")
    public String showEditReview(@PathVariable Long id, HttpSession session, Model model) {
        User loggedIn = (User) session.getAttribute("loggedInUser");
        if (loggedIn == null) return "redirect:/login";

        FoodReview review = foodReviewService.getReviewById(id);
        if (review == null || !review.getUserId().equals(loggedIn.getId()))
            return "redirect:/reviews";

        if (!review.isEditable()) {
            model.addAttribute("error",
                    "This review can no longer be edited — the 24-hour window has passed.");
            model.addAttribute("reviews", foodReviewService.getAllReviews("newest"));
            model.addAttribute("sort", "newest");
            return "reviews";
        }

        model.addAttribute("review", review);
        return "editReview";
    }

    @PostMapping("/reviews/edit/{id}")
    public String submitEdit(
            @PathVariable Long id,
            @RequestParam("foodName") String foodName,
            @RequestParam("location") String location,
            @RequestParam("rating") int rating,
            @RequestParam("reviewText") String reviewText,
            HttpSession session) {

        User loggedIn = (User) session.getAttribute("loggedInUser");
        if (loggedIn == null) return "redirect:/login";

        FoodReview updated = new FoodReview();
        updated.setFoodName(foodName);
        updated.setLocation(location);
        updated.setRating(rating);
        updated.setReviewText(reviewText);

        foodReviewService.updateReview(id, updated);
        return "redirect:/reviews";
    }

    @PostMapping("/reviews/delete/{id}")
    public String deleteReview(@PathVariable Long id, HttpSession session) {
        User loggedIn = (User) session.getAttribute("loggedInUser");
        if (loggedIn == null) return "redirect:/login";

        foodReviewService.deleteReview(id, loggedIn.getId());
        return "redirect:/reviews";
    }


    // Admin can delete ANY review regardless of ownership
    @PostMapping("/reviews/admin-delete/{id}")
    public String adminDeleteReview(@PathVariable Long id, HttpSession session) {
        User loggedIn = (User) session.getAttribute("loggedInUser");
        if (loggedIn == null || !loggedIn.isAdmin()) return "redirect:/";
        foodReviewService.deleteReviewAdmin(id);
        return "redirect:/reviews";
    }

    @GetMapping("/profile")
    public String showProfile(HttpSession session, Model model) {
        User loggedIn = (User) session.getAttribute("loggedInUser");
        if (loggedIn != null) {
            model.addAttribute("user", loggedIn);
            model.addAttribute("reviews",
                    foodReviewService.getReviewsByUser(loggedIn.getId()));
        }
        return "profile";
    }

    // ===================== REST API (Postman) =====================

    @GetMapping("/api/reviews")
    @ResponseBody
    public List<FoodReview> getAllReviews(
            @RequestParam(value = "sort", defaultValue = "newest") String sort) {
        return foodReviewService.getAllReviews(sort);
    }

    @PostMapping("/api/reviews")
    @ResponseBody
    public ResponseEntity<?> createReview(
            @Valid @RequestBody FoodReview review,
            BindingResult result,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        String username = extractUsername(authHeader);
        if (username == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("status", "error", "message", "JWT token required"));
        }

        if (result.hasErrors()) {
            Map<String, String> errors = new HashMap<>();
            for (FieldError e : result.getFieldErrors())
                errors.put(e.getField(), e.getDefaultMessage());
            return ResponseEntity.badRequest()
                    .body(Map.of("status", "error", "errors", errors));
        }

        FoodReview saved = foodReviewService.addReview(
                review.getUserId() != null ? review.getUserId() : 0L,
                review.getReviewerName() != null ? review.getReviewerName() : username,
                review.getFoodName(), review.getLocation(),
                review.getRating(), review.getReviewText(), null);

        return ResponseEntity.ok(Map.of("status", "success", "review", saved));
    }

    @GetMapping("/api/reviews/{id}")
    @ResponseBody
    public ResponseEntity<?> getReviewById(@PathVariable Long id) {
        FoodReview review = foodReviewService.getReviewById(id);
        if (review == null) return ResponseEntity.status(404)
                .body(Map.of("status", "error", "message", "Review not found"));
        return ResponseEntity.ok(review);
    }

    @PutMapping("/api/reviews/{id}")
    @ResponseBody
    public ResponseEntity<?> updateReview(
            @PathVariable Long id,
            @RequestBody FoodReview review,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (extractUsername(authHeader) == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("status", "error", "message", "JWT token required"));
        }

        FoodReview updated = foodReviewService.updateReview(id, review);
        if (updated == null) return ResponseEntity.status(400)
                .body(Map.of("status", "error",
                        "message", "Review not found or 24-hour edit window has passed"));
        return ResponseEntity.ok(Map.of("status", "success", "review", updated));
    }

    @DeleteMapping("/api/reviews/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteReview(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (extractUsername(authHeader) == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("status", "error", "message", "JWT token required"));
        }

        boolean deleted = foodReviewService.deleteReviewAdmin(id);
        if (!deleted) return ResponseEntity.status(404)
                .body(Map.of("status", "error", "message", "Review not found"));
        return ResponseEntity.ok(Map.of("status", "success", "message", "Review deleted"));
    }

    // ===================== IMAGE UPLOAD =====================

    /**
     * Saves the uploaded image into the deployed webapp's /uploads/ folder.
     *
     * Uses ServletContext.getRealPath("/uploads") to get the absolute path
     * of the uploads folder INSIDE the running webapp — not the source folder,
     * not the Tomcat bin folder, but the actual deployed location:
     *
     *   [tomcat]/webapps/SpringMvcHelloWorld/uploads/
     *
     * This is the same folder that dispatcher-servlet.xml serves at /uploads/**
     * so the URL and the save path always match.
     *
     * Returns the relative URL path "uploads/filename.jpg" which is stored in
     * the database and used in JSP as: ${pageContext.request.contextPath}/uploads/filename.jpg
     */
    private String saveImage(MultipartFile image) {
        try {
            // Get the real absolute path of /uploads inside the deployed webapp
            String uploadDirPath = servletContext.getRealPath("/uploads");
            File uploadDir = new File(uploadDirPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String originalName = image.getOriginalFilename();
            String extension = (originalName != null && originalName.contains("."))
                    ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
            String fileName = UUID.randomUUID() + extension;

            File dest = new File(uploadDir, fileName);
            image.transferTo(dest);

            // Return the relative path stored in DB — used in JSP with contextPath prefix
            return "uploads/" + fileName;

        } catch (IOException e) {
            return null;
        }
    }

    private String extractUsername(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) return null;
        try {
            return jwtUtil.validateToken(authHeader.substring(7)).getSubject();
        } catch (Exception e) {
            return null;
        }
    }
}
