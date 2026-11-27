package com.apothecary.user.dto;

import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {

    private String name;

    private String phone;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    public UpdateProfileRequest() {}

    public UpdateProfileRequest(String name, String phone, String password) {
        this.name = name;
        this.phone = phone;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
