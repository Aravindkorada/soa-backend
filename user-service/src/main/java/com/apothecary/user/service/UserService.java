package com.apothecary.user.service;

import com.apothecary.user.dto.AuthResponse;
import com.apothecary.user.dto.LoginRequest;
import com.apothecary.user.dto.RegisterRequest;
import com.apothecary.user.dto.UpdateProfileRequest;
import com.apothecary.user.dto.UserDTO;

import java.util.List;

public interface UserService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserDTO getUserById(Long id);

    UserDTO getUserById(Long id, Long currentUserId, String currentRole);

    UserDTO getUserByEmail(String email);

    List<UserDTO> getAllUsers();

    UserDTO updateUser(Long id, UpdateProfileRequest request, Long currentUserId, String currentRole);

    void deleteUser(Long id, Long currentUserId, String currentRole);
}
