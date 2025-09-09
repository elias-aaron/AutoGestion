/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.sql.Timestamp;
import services.PasswordUtil;

/**
 *
 * @author samsung
 */
public class User {
    private int id;
    private String name;
    private String email;
    private String password;
    private String role;
    private String phone;
    private byte[] avatar;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private String companyName;
private String companyAddress;
private String companyPhone;
private String companyEmail;
    public User() {}

    public User(int id, String name, String email, String password, String role, 
                String phone, byte[] avatar, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.phone = phone;
        this.avatar = avatar;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
        public String getPassword() {
        return password;
    }
    public void setPassword(String password) { this.password = password; } // Store plain text temporarily
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() {
    return phone;
}

public void setPhone(String phone) {
    this.phone = phone;
}
public byte[] getAvatar() {
    return avatar;
}

public void setAvatar(byte[] avatar) {
    this.avatar = avatar;
}
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }
    public String getCompanyName() {
    return companyName;
}


    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public String getCompanyPhone() {
        return companyPhone;
    }

    public void setCompanyPhone(String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public String getCompanyEmail() {
        return companyEmail;
    }

    public void setCompanyEmail(String companyEmail) {
        this.companyEmail = companyEmail;
    }
    public void setHashedPassword(String hashedPassword) { this.password = hashedPassword; } 
}
