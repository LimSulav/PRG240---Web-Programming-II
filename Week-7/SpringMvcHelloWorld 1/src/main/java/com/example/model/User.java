package com.example.model;

public class User {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String password;
    private boolean admin;

    public User() {}

    public User(String fullName, String email, String phone, String password) {
        this.fullName = fullName;
        this.email    = email;
        this.phone    = phone;
        this.password = password;
        this.admin    = false;
    }

    public Long getId()                 { return id; }
    public void setId(Long id)          { this.id = id; }

    public String getFullName()         { return fullName; }
    public void setFullName(String v)   { this.fullName = v; }

    public String getEmail()            { return email; }
    public void setEmail(String v)      { this.email = v; }

    public String getPhone()            { return phone; }
    public void setPhone(String v)      { this.phone = v; }

    public String getPassword()         { return password; }
    public void setPassword(String v)   { this.password = v; }

    public boolean isAdmin()            { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }
}
