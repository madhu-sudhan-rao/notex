package com.app.notion_be.controller;

import com.app.notion_be.dto.ApiResponse;
import com.app.notion_be.dto.UpdateUserRequestDTO;
import com.app.notion_be.model.User;
import com.app.notion_be.repository.UserRepository;
import com.app.notion_be.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/users")
public class UserController {

    private MongoTemplate mongoTemplate;
    private final UserRepository userRepository;
    private final UserService userService;

    @Autowired
    public UserController(UserRepository userRepository, MongoTemplate mongoTemplate, UserService userService) {
        this.userRepository = userRepository;
        this.mongoTemplate = mongoTemplate;
        this.userService = userService;
    }

    @PostMapping
    public User createUser(@RequestBody User user) {
        Date currentDateTime = new Date();
        user.setCreatedAt(currentDateTime);
        user.setUpdatedAt(currentDateTime);

        return userRepository.save(user);
    }

    @GetMapping
    public List<User> getAllUsers() {
        System.out.println("DB name: " + mongoTemplate.getDb().getName());
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public ApiResponse getUserById(@PathVariable String id) {
        User existingUser = userRepository.findById(id).orElse(null);

        if(existingUser == null) {
            return new ApiResponse(
                    false,
                    "User not found.",
                    null,
                    HttpStatus.NOT_FOUND.value()
            );
        }

        return new ApiResponse(
                true,
                "User updated successfully.",
                userRepository.save(existingUser),
                HttpStatus.OK.value()
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateUserById(@PathVariable String id, @RequestBody UpdateUserRequestDTO user) {
        User updatedUser = userService.updateUser(id, user);

        ApiResponse response = new ApiResponse(
                true,
                "User updated successfully.",
                updatedUser,
                HttpStatus.OK.value()
        );

        return ResponseEntity.ok(response);

    }

    // DELETE USER
    @DeleteMapping("/{id}")
    public ApiResponse deleteUser(@PathVariable String id) {

        userRepository.deleteById(id);

        return new ApiResponse(
                true,
                "User deleted successfully",
                null,
                HttpStatus.OK.value()
        );
    }


}
