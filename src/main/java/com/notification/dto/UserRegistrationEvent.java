package com.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationEvent {
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private String profilePicture;
    private LocalDateTime registrationDate;
    private String registrationSource; // web, mobile app, etc.
    
    // Additional user details
    private String address;
    private String city;
    private String state;
    private String country;
    private String jobTitle;
    private String experience;
}