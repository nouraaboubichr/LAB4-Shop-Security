package com.example.shop.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity @Table(name="users")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=50)
    private String username;
    @Column(nullable=false, unique=true, length=100)
    private String email;
    @JsonIgnore @Column(nullable=false, length=255)
    private String password;
    @Column(nullable=false, length=20)
    private String role;
    public User() {}
    public User(String username, String email, String password, String role) {
        this.username=username; this.email=email; this.password=password; this.role=role;
    }
    public Long getId(){return id;}
    public String getUsername(){return username;}
    public void setUsername(String u){username=u;}
    public String getEmail(){return email;}
    public void setEmail(String e){email=e;}
    public String getPassword(){return password;}
    public void setPassword(String p){password=p;}
    public String getRole(){return role;}
    public void setRole(String r){role=r;}
}
