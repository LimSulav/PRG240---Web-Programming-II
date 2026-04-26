package com.example.service;

import com.example.dao.UserDAO;
import com.example.dto.UserDTO;
import com.example.model.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User registerUser(String fullName, String email, String phone, String password) {
        UserDTO dto = new UserDTO(fullName, email, phone, password);
        UserDTO saved = userDAO.save(dto);
        return toUser(saved);
    }

    /**
     * Login:
     *  - email="admin", password="admin" -> hardcoded admin account
     *  - otherwise -> check database by email first, then by fullName
     */
    public User login(String emailOrUsername, String password) {

        if ("admin".equals(emailOrUsername) && "admin".equals(password)) {
            User admin = new User("Administrator", "admin", "N/A", "admin");
            admin.setId(0L);
            admin.setAdmin(true);
            return admin;
        }

        UserDTO dto = userDAO.findByEmail(emailOrUsername);

        if (dto == null) {
            dto = userDAO.findByFullName(emailOrUsername);
        }

        if (dto != null && dto.getPassword().equals(password)) {
            return toUser(dto);
        }

        return null;
    }

    public List<User> getAllUsers() {
        List<UserDTO> dtos = userDAO.findAll();
        List<User> users = new ArrayList<>();
        for (UserDTO dto : dtos) {
            users.add(toUser(dto));
        }
        return users;
    }

    public User getUserById(Long id) {
        UserDTO dto = userDAO.findById(id);
        return dto == null ? null : toUser(dto);
    }

    public User updateUser(Long id, User user) {
        if (user == null) {
            return null;
        }

        UserDTO existing = userDAO.findById(id);
        if (existing == null) {
            return null;
        }

        String fullName = isBlank(user.getFullName()) ? existing.getFullName() : user.getFullName();
        String email = isBlank(user.getEmail()) ? existing.getEmail() : user.getEmail();
        String phone = isBlank(user.getPhone()) ? existing.getPhone() : user.getPhone();
        String password = isBlank(user.getPassword()) ? existing.getPassword() : user.getPassword();

        UserDTO updatedDto = new UserDTO(id, fullName, email, phone, password);
        UserDTO saved = userDAO.update(updatedDto);

        return saved == null ? null : toUser(saved);
    }

    public boolean deleteUser(Long id) {
        return userDAO.delete(id);
    }

    private User toUser(UserDTO dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setPassword(dto.getPassword());
        user.setAdmin(false);
        return user;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public int deleteAllUsers() {
        return userDAO.deleteAll();
    }
}