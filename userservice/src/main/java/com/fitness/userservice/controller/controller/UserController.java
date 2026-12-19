package com.fitness.userservice.controller.controller;

import com.fitness.userservice.controller.dto.RegisterRequest;
import com.fitness.userservice.controller.dto.UserResponse;
import com.fitness.userservice.service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@AllArgsConstructor
public class UserController {


    private UserService userService;


    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUSerProfiler(@PathVariable String userId){
        return ResponseEntity.ok(userService.getUserProfile(userId));
    }



    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request ){
        return ResponseEntity.ok(userService.register(request));
    }

    @GetMapping("/{userId}/validate")
    public ResponseEntity<Boolean> validateUSer(@PathVariable String userId){
        return ResponseEntity.ok(userService.existByUserId(userId));
    }

}





