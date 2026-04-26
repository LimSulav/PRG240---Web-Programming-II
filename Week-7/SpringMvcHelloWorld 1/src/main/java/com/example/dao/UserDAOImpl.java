package com.example.dao;

import com.example.dto.UserDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserDAOImpl implements UserDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private void ensureTableExists() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "full_name VARCHAR(255)," +
                "email VARCHAR(255)," +
                "phone VARCHAR(50)," +
                "password VARCHAR(255)" +
                ")";
        jdbcTemplate.execute(sql);
    }

    @Override
    public UserDTO save(UserDTO user) {
        ensureTableExists();
        System.out.println("USERS TABLE CREATED");

        String sql = "INSERT INTO users (full_name, email, phone, password) VALUES (?, ?, ?, ?)";

        jdbcTemplate.update(sql,
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getPassword()
        );

        return user;
    }

    @Override
    public UserDTO findByEmail(String email) {
        ensureTableExists();

        String sql = "SELECT * FROM users WHERE email = ?";

        List<UserDTO> users = jdbcTemplate.query(sql, new Object[]{email}, (rs, rowNum) ->
                new UserDTO(
                        rs.getLong("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("password")
                )
        );

        return users.isEmpty() ? null : users.get(0);
    }

    @Override
    public UserDTO findByFullName(String fullName) {
        ensureTableExists();

        String sql = "SELECT * FROM users WHERE full_name = ?";

        List<UserDTO> users = jdbcTemplate.query(sql, new Object[]{fullName}, (rs, rowNum) ->
                new UserDTO(
                        rs.getLong("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("password")
                )
        );

        return users.isEmpty() ? null : users.get(0);
    }

    @Override
    public UserDTO findById(Long id) {
        ensureTableExists();

        String sql = "SELECT * FROM users WHERE id = ?";

        List<UserDTO> users = jdbcTemplate.query(sql, new Object[]{id}, (rs, rowNum) ->
                new UserDTO(
                        rs.getLong("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("password")
                )
        );

        return users.isEmpty() ? null : users.get(0);
    }

    @Override
    public UserDTO update(UserDTO user) {
        ensureTableExists();

        if (user == null || user.getId() == null) {
            return null;
        }

        String sql = "UPDATE users SET full_name = ?, email = ?, phone = ?, password = ? WHERE id = ?";

        int rowsUpdated = jdbcTemplate.update(sql,
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getPassword(),
                user.getId()
        );

        return rowsUpdated > 0 ? findById(user.getId()) : null;
    }

    @Override
    public List<UserDTO> findAll() {
        ensureTableExists();

        String sql = "SELECT * FROM users";

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new UserDTO(
                        rs.getLong("id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("password")
                )
        );
    }

    @Override
    public boolean delete(Long id) {
        ensureTableExists();

        String sql = "DELETE FROM users WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    @Override
    public int deleteAll() {
        ensureTableExists();
        String sql = "DELETE FROM users";
        return jdbcTemplate.update(sql);
    }
}