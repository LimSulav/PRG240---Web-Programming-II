package com.example.dao;

import com.example.model.FoodReview;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class FoodReviewDAOImpl implements FoodReviewDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private void ensureTableExists() {
        String sql = "CREATE TABLE IF NOT EXISTS food_reviews (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "user_id BIGINT NOT NULL," +
                "reviewer_name VARCHAR(255)," +
                "food_name VARCHAR(255) NOT NULL," +
                "location VARCHAR(255) NOT NULL," +
                "rating INT NOT NULL," +
                "review_text VARCHAR(2000) NOT NULL," +
                "image_path VARCHAR(500)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        jdbcTemplate.execute(sql);
    }

    private final RowMapper<FoodReview> rowMapper = (rs, rowNum) -> {
        FoodReview r = new FoodReview();
        r.setId(rs.getLong("id"));
        r.setUserId(rs.getLong("user_id"));
        r.setReviewerName(rs.getString("reviewer_name"));
        r.setFoodName(rs.getString("food_name"));
        r.setLocation(rs.getString("location"));
        r.setRating(rs.getInt("rating"));
        r.setReviewText(rs.getString("review_text"));
        r.setImagePath(rs.getString("image_path"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        return r;
    };

    @Override
    public FoodReview save(FoodReview review) {
        ensureTableExists();
        String sql = "INSERT INTO food_reviews " +
                "(user_id, reviewer_name, food_name, location, rating, review_text, image_path, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"ID"});
            ps.setLong(1, review.getUserId());
            ps.setString(2, review.getReviewerName());
            ps.setString(3, review.getFoodName());
            ps.setString(4, review.getLocation());
            ps.setInt(5, review.getRating());
            ps.setString(6, review.getReviewText());
            ps.setString(7, review.getImagePath());
            ps.setTimestamp(8, Timestamp.valueOf(
                    review.getCreatedAt() != null ? review.getCreatedAt() : LocalDateTime.now()));
            return ps;
        }, keyHolder);

        Number key = keyHolder.getKeyAs(Long.class);
        if (key != null) review.setId(key.longValue());
        return review;
    }

    @Override
    public FoodReview findById(Long id) {
        ensureTableExists();
        String sql = "SELECT * FROM food_reviews WHERE id = ?";
        List<FoodReview> results = jdbcTemplate.query(sql, rowMapper, id);
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public List<FoodReview> findAll(String sort) {
        ensureTableExists();
        String orderBy = "rating".equals(sort) ? "rating DESC" : "created_at DESC";
        return jdbcTemplate.query("SELECT * FROM food_reviews ORDER BY " + orderBy, rowMapper);
    }

    @Override
    public List<FoodReview> findByUserId(Long userId) {
        ensureTableExists();
        return jdbcTemplate.query(
                "SELECT * FROM food_reviews WHERE user_id = ? ORDER BY created_at DESC",
                rowMapper, userId);
    }

    @Override
    public FoodReview update(Long id, FoodReview review) {
        ensureTableExists();
        String sql = "UPDATE food_reviews SET food_name=?, location=?, rating=?, review_text=? WHERE id=?";
        int rows = jdbcTemplate.update(sql,
                review.getFoodName(), review.getLocation(),
                review.getRating(), review.getReviewText(), id);
        if (rows == 0) return null;
        return findById(id);
    }

    @Override
    public boolean delete(Long id) {
        ensureTableExists();
        return jdbcTemplate.update("DELETE FROM food_reviews WHERE id = ?", id) > 0;
    }
}
