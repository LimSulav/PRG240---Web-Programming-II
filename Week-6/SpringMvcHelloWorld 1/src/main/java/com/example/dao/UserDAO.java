package com.example.dao;

import com.example.dto.UserDTO;
import java.util.List;

public interface UserDAO {

    UserDTO save(UserDTO user);

    UserDTO findByEmail(String email);

    List<UserDTO> findAll();

    boolean delete(Long id);
}