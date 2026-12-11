package com.example.ecom.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
public class AddressDto {
    private String street;
    private String city;
    private String state;
    private String country;
    private String pincode;
}
