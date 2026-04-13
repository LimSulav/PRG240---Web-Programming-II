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

    public User login(String email, String password) {

        UserDTO dto = userDAO.findByEmail(email);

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

    private User toUser(UserDTO dto) {
        User user = new User();
        user.setId(dto.getId());
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setPassword(dto.getPassword());
        return user;
    }
}