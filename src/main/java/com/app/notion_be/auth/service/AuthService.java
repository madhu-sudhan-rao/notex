package com.app.notion_be.auth.service;

import com.app.notion_be.auth.dto.AuthResponseDTO;
import com.app.notion_be.auth.dto.LoginRequestDTO;
import com.app.notion_be.auth.dto.SignupRequestDTO;
import com.app.notion_be.dto.CreateUserDTO;
import com.app.notion_be.exception.BadRequestException;
import com.app.notion_be.exception.ResourceNotFoundException;
import com.app.notion_be.model.User;
import com.app.notion_be.repository.UserRepository;
import com.app.notion_be.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final UserService userService;
    private final JWTService jwtService;

    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(
            UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder,
            UserService userService,
            JWTService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    public User signUp(SignupRequestDTO signupRequestDTO) {

        // check if user already exists
        boolean userExists = userService.isUserAlreadyExists(signupRequestDTO.getEmail());

        if(userExists) {
            throw new BadRequestException("User already exists");

        }

        CreateUserDTO createUserDTO = new CreateUserDTO();
        createUserDTO.setName(signupRequestDTO.getName());
        createUserDTO.setEmail(signupRequestDTO.getEmail());
        createUserDTO.setProfilePic(signupRequestDTO.getProfilePic());
        createUserDTO.setPassword(
                passwordEncoder.encode(signupRequestDTO.getPassword())
        );

        return userService.createUser(createUserDTO);

    }

    public AuthResponseDTO login(LoginRequestDTO loginRequestDTO) {
        // check email exists
        User existingUser = userService.getUserByEmail(loginRequestDTO.getEmail());

        System.out.println(existingUser.getName());

        if(existingUser == null) {
            throw new ResourceNotFoundException("User not found");
        }

        // Validate user
        // is password matched;
        boolean isPasswordMatched = passwordEncoder.matches(loginRequestDTO.getPassword(), existingUser.getPassword());

        if(!isPasswordMatched) {
            throw new BadRequestException("Invalid Credentials");
        }

        String token = jwtService.generateToken(loginRequestDTO.getEmail(), existingUser.getId());

        return new AuthResponseDTO(token, existingUser);


    }
}
