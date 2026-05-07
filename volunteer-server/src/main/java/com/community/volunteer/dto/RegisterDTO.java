package com.community.volunteer.dto;

import lombok.Data;

@Data
public class RegisterDTO {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String address;
    private String skills;
    private String introduction;
}
