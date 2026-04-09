package com.workshop.backend.service;

import com.workshop.backend.dto.*;
import com.workshop.backend.model.User;
import com.workshop.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public ApiResponse<UserDTO> login(LoginRequest request) {
        return userRepository.findByEmail(request.getEmail())
                .map(user -> {
                    if (user.getPassword().equals(request.getPassword())) {
                        return ApiResponse.success("Login successful", toDTO(user));
                    }
                    return ApiResponse.<UserDTO>error("Invalid email or password");
                })
                .orElse(ApiResponse.error("Invalid email or password"));
    }

    public ApiResponse<UserDTO> register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            return ApiResponse.error("Email already registered");
        }
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(User.Role.valueOf(request.getRole()));
        User saved = userRepository.save(user);
        return ApiResponse.success("Account created successfully", toDTO(saved));
    }

    public ApiResponse<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userRepository.findAll()
                .stream().map(this::toDTO).collect(Collectors.toList());
        return ApiResponse.success("Users fetched", users);
    }

    public ApiResponse<UserDTO> getUserById(Long id) {
        return userRepository.findById(id)
                .map(user -> ApiResponse.success("User found", toDTO(user)))
                .orElse(ApiResponse.error("User not found"));
    }

    public ApiResponse<String> deleteUser(Long id) {
        if (!userRepository.existsById(id)) return ApiResponse.error("User not found");
        userRepository.deleteById(id);
        return ApiResponse.success("User deleted", null);
    }

    public UserDTO toDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        dto.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
        return dto;
    }
}
