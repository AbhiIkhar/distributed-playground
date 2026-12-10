package com.example.ecom.controller;


import com.example.ecom.User;
import com.example.ecom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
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
    public ResponseEntity <List<User>> getAllUser(){
        return ResponseEntity.ok(userService.fetchAllUser());
    }
    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id){
        return userService.fetchUser(id)
                .map(user -> ResponseEntity.ok(user))
                .orElseGet(()-> ResponseEntity.notFound().build());
    }
    @PutMapping("/users/{id}")
    public ResponseEntity<String> updateUser(@PathVariable Long id, @RequestBody User user){
         boolean userUpdated = userService.updateUser(id,user);
         if(userUpdated == false) {
//             System.out.println("Haribol");
            return  new ResponseEntity<>("User Not Found",HttpStatus.NOT_FOUND);
         }
         return new ResponseEntity<>("Updated the user",HttpStatus.ACCEPTED);
    }

    @PostMapping("/users")
    public ResponseEntity <String> createUser(@RequestBody User user){
        userService.addUser(user);
         return new ResponseEntity<>( "User added successfully",HttpStatus.ACCEPTED);
    }
}
