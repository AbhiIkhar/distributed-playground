package com.example.ecom.service;

import com.example.ecom.User;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    private List<User> usersList = new ArrayList<>();
    private Long id =0L;

    public List<User> fetchAllUser(){
        return usersList;
    }

    public void addUser(User user){
        user.setId(id++);
        usersList.add(user);
    }

    public Optional<User> fetchUser(Long id) {
        return usersList.stream().filter(user->user.getId() == id).findAny();
    }
    public boolean updateUser(Long id, User userUpdated){
        for(User u: usersList){
            if(u.getId() == id){
                System.out.println(id);
                u.setFirstName(userUpdated.getFirstName());
                u.setLastName(userUpdated.getLastName());
                return true;
            }
        }
        return usersList.stream()
                .filter(user -> user.getId().equals(id))
                .findAny()
                .map(user ->
                {user.setLastName(userUpdated.getLastName());
                    user.setFirstName(userUpdated.getFirstName());
                    return true;})
                .orElse(false);
    }
}
