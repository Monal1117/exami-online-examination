package com.example.exami.Model;

public class user {
    private String name;
    private String email;
    private String password;

    // Constructor with 3 parameters
    public user(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
