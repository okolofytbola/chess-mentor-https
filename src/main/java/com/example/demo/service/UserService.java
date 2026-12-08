package com.example.demo.service;

import com.example.demo.model.UserModel;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;

public interface UserService extends UserDetailsService {
    List<UserModel> findAll();
    UserModel findById(Long id);
    List<UserModel> findByUsername(String username);
    UserModel addUser(UserModel user);
    UserModel updateUser(UserModel user);
    void deleteUser(Long id);
}
