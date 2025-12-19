package com.example.tp;

public class UserModel {
    private long id;
    private String name;
    private String password;
    private String role;

    private String email;

    public UserModel() {}
    public UserModel(long id, String name, String password,String email, String role) {
        this.id = id; this.name = name;
        this.password=password;
        this.role = role;
        this.email = email;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getPassword() { return password; }
    public String getRole() { return role; }

    public void setName(String name) {
        this.name = name;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
