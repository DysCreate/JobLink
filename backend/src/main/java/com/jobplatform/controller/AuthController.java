package com.jobplatform.controller;

import com.jobplatform.dao.UserDAO;
import com.jobplatform.dao.UserDAOImpl;
import com.jobplatform.dto.AuthResponse;
import com.jobplatform.dto.ErrorResponse;
import com.jobplatform.dto.LoginRequest;
import com.jobplatform.dto.RegisterRequest;
import com.jobplatform.model.User;
import com.jobplatform.util.JWTUtil;
import io.javalin.http.Context;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AuthController {
    private final UserDAO userDAO = new UserDAOImpl();

    public void register(Context ctx) {
        try {
            RegisterRequest request = ctx.bodyAsClass(RegisterRequest.class);

            // Validate input
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Name is required"));
                return;
            }
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Email is required"));
                return;
            }
            if (request.getPassword() == null || request.getPassword().length() < 6) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Password must be at least 6 characters"));
                return;
            }
            if (request.getRole() == null || (!request.getRole().equals("EMPLOYER") && !request.getRole().equals("EMPLOYEE"))) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Role must be EMPLOYER or EMPLOYEE"));
                return;
            }

            // Check if user already exists
            Optional<User> existingUser = userDAO.findByEmail(request.getEmail());
            if (existingUser.isPresent()) {
                ctx.status(409).json(new ErrorResponse("USER_EXISTS", "User with this email already exists"));
                return;
            }

            // Create new user
            User user = new User();
            user.setName(request.getName());
            user.setEmail(request.getEmail());
            user.setPassword(BCrypt.hashpw(request.getPassword(), BCrypt.gensalt()));
            user.setRole(User.Role.valueOf(request.getRole()));

            // If employee, capture experience fields (optional)
            if (user.getRole() == User.Role.EMPLOYEE) {
                user.setJobTitle(request.getJobTitle());
                user.setExperienceYears(request.getExperienceYears());
                user.setExperienceSummary(request.getExperienceSummary());
            }

            user = userDAO.save(user);

            // Generate JWT token
            String token = JWTUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

            AuthResponse response = new AuthResponse(
                    token,
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole().name()
            );

            ctx.status(201).json(response);
        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred during registration"));
        }
    }

    public void login(Context ctx) {
        try {
            LoginRequest request = ctx.bodyAsClass(LoginRequest.class);

            // Validate input
            if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Email is required"));
                return;
            }
            if (request.getPassword() == null || request.getPassword().isEmpty()) {
                ctx.status(400).json(new ErrorResponse("VALIDATION_ERROR", "Password is required"));
                return;
            }

            // Find user by email
            Optional<User> userOptional = userDAO.findByEmail(request.getEmail());
            if (userOptional.isEmpty()) {
                ctx.status(401).json(new ErrorResponse("INVALID_CREDENTIALS", "Invalid email or password"));
                return;
            }

            User user = userOptional.get();

            // Verify password
            if (!BCrypt.checkpw(request.getPassword(), user.getPassword())) {
                ctx.status(401).json(new ErrorResponse("INVALID_CREDENTIALS", "Invalid email or password"));
                return;
            }

            // Generate JWT token
            String token = JWTUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

            AuthResponse response = new AuthResponse(
                    token,
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole().name()
            );

            ctx.status(200).json(response);
        } catch (Exception e) {
            e.printStackTrace();
            ctx.status(500).json(new ErrorResponse("SERVER_ERROR", "An error occurred during login"));
        }
    }
}
