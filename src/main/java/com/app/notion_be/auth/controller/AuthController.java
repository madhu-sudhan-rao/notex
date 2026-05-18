package com.app.notion_be.auth.controller;

import com.app.notion_be.auth.dto.AuthResponseDTO;
import com.app.notion_be.auth.dto.LoginRequestDTO;
import com.app.notion_be.auth.dto.SignupRequestDTO;
import com.app.notion_be.auth.service.AuthService;
import com.app.notion_be.dto.ApiResponse;
import com.app.notion_be.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private AuthService authService;

    @Autowired
    public AuthController(
            AuthService authService
    ) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse> signup(
            @RequestBody SignupRequestDTO signupRequestDTO
    ) {
        User newUser = authService.signUp(signupRequestDTO);
        ApiResponse response = new ApiResponse(
                true,
                "User created successfully",
                newUser,
                HttpStatus.CREATED.value()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(
            @RequestBody LoginRequestDTO loginRequestDTO
    ) {

        AuthResponseDTO authResponseDTO = authService.login(loginRequestDTO);
        ApiResponse response = new ApiResponse(
                true,
                "User Login Success",
                authResponseDTO,
                HttpStatus.OK.value()
        );

        return ResponseEntity.status(HttpStatus.OK)
                .body(response);

    }
}
