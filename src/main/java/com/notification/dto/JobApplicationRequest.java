package com.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobApplicationRequest {
    private String userEmail;
    private String userName = "Jane Smith";
    private String jobTitle = "Software Developer";
    private String companyName = "Tech Corp";
}