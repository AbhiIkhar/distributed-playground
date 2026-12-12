package com.example.ecom.service;

import com.example.ecom.dto.AddressDto;
import com.example.ecom.dto.UserRequest;
import com.example.ecom.dto.UserResponse;
import com.example.ecom.model.Address;
import com.example.ecom.model.User;
import com.example.ecom.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> fetchAllUser(){
        return userRepository.findAll().stream().map(this::mapUsertoUserResponse).collect(Collectors.toList());
    }

    public void addUser(UserRequest userRequest){
        User user = new User();
        mapUserRequestToUser(userRequest,user);
        userRepository.save(user);
    }

    public Optional<UserResponse> fetchUser(Long id) {
        return userRepository.findById(id).map(this::mapUsertoUserResponse);
    }
    public boolean updateUser(Long id, UserRequest userRequest){
        return userRepository.findById(id)
                .map(existingUser -> {
                      mapUserRequestToUser(userRequest,existingUser);

                    userRepository.save(existingUser);
                    return true;
                })
                .orElse(false);
    }

    private void mapUserRequestToUser(UserRequest userRequest, User existingUser) {
        existingUser.setFirstName(userRequest.getFirstName());
        existingUser.setLastName(userRequest.getLastName());
        existingUser.setEmail(userRequest.getEmail());
        existingUser.setPhone(userRequest.getPhone());
        if(userRequest.getAddress() != null){
            Address address = new Address();
            address.setStreet(userRequest.getAddress().getStreet());
            address.setCity(userRequest.getAddress().getCity());
            address.setCountry(userRequest.getAddress().getCountry());
            address.setPincode(userRequest.getAddress().getPincode());
            address.setState(userRequest.getAddress().getState());

            existingUser.setAddress(address);
        }
    }

    public UserResponse mapUsertoUserResponse(User user){
        UserResponse userResponse = new UserResponse();
        userResponse.setFirstName(user.getFirstName());
        userResponse.setLastName(user.getLastName());
        userResponse.setEmail(user.getEmail());
        userResponse.setPhone(user.getPhone());

        if(user.getAddress() != null){
            AddressDto addressDto = new AddressDto();
            addressDto.setCity(user.getAddress().getCity());
            addressDto.setCountry(user.getAddress().getCountry());
            addressDto.setPincode(user.getAddress().getPincode());
            addressDto.setState(user.getAddress().getState());
            addressDto.setStreet(user.getAddress().getStreet());

            userResponse.setAddress(addressDto);
        }
        return userResponse;
    }
}
