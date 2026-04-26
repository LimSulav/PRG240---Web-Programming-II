package com.example.dao;

import com.example.dto.UserDTO;
import java.util.List;

public interface UserDAO {

    UserDTO save(UserDTO user);

    UserDTO findByEmail(String email);

    UserDTO findByFullName(String fullName);

    UserDTO findById(Long id);

    UserDTO update(UserDTO user);

    List<UserDTO> findAll();

    boolean delete(Long id);

    int deleteAll();
}