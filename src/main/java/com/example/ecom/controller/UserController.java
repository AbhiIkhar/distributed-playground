package com.example.ecom.controller;


import com.example.ecom.dto.UserRequest;
import com.example.ecom.dto.UserResponse;
import com.example.ecom.model.User;
import com.example.ecom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api1")
public class UserController {
    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public ResponseEntity <List<UserResponse>> getAllUser(){
        return ResponseEntity.ok(userService.fetchAllUser());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponse> getUser(@PathVariable Long id){
        return userService.fetchUser(id)
                .map(userResponse -> ResponseEntity.ok(userResponse))
                .orElseGet(()-> ResponseEntity.notFound().build());
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody UserRequest userRequest){
         boolean userUpdated = userService.updateUser(id,userRequest);
         if(userUpdated == false) {
            return  new ResponseEntity<>("User Not Found",HttpStatus.NOT_FOUND);
         }
         return new ResponseEntity<>("Updated the user",HttpStatus.ACCEPTED);
    }

    @PostMapping("/users")
    public ResponseEntity <String> createUser(@RequestBody UserRequest userRequest){
        userService.addUser(userRequest);
         return new ResponseEntity<>( "User added successfully",HttpStatus.ACCEPTED);
    }
}
