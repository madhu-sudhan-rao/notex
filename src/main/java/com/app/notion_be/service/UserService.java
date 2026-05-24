package com.app.notion_be.service;

import com.app.notion_be.dto.CreateUserDTO;
import com.app.notion_be.dto.UpdateUserRequestDTO;
import com.app.notion_be.exception.BadRequestException;
import com.app.notion_be.exception.ResourceNotFoundException;
import com.app.notion_be.model.User;
import com.app.notion_be.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository, MongoTemplate mongoTemplate) {
        this.userRepository = userRepository;
    }


    public User updateUser(String id, UpdateUserRequestDTO user) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));

        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setProfilePic(user.getProfilePic());
        existingUser.setUpdatedAt(new Date());

        return userRepository.save(existingUser);
    }

    public User createUser(CreateUserDTO createUserDTO) {
        try {
            User newUser = new User();
            newUser.setName(createUserDTO.getName());
            newUser.setEmail(createUserDTO.getEmail());
            newUser.setProfilePic(createUserDTO.getProfilePic());
            newUser.setPassword(createUserDTO.getPassword());
            newUser.setCreatedAt(new Date());

            return userRepository.save(newUser);
        } catch (Exception ex) {
            throw new BadRequestException("Failed to create user");
        }

    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User getUserById(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return  user;
    }

    public boolean isUserAlreadyExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }

}
