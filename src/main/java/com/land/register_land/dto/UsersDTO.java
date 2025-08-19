package com.land.register_land.dto;

import com.land.register_land.model.Users;

public class UsersDTO {
    private Integer userid;
    private String username;
    private String password;
    private String role;

    public UsersDTO() {
    }

    public UsersDTO(Integer userid, String username, String role) {
        this.userid = userid;
        this.username = username;
        this.role = role;
    }

    public Integer getUserid() {
        return userid;
    }

    public void setUserid(Integer userid) {
        this.userid = userid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Users toEntity() {
        Users user = new Users();
        user.setUserid(this.userid);
        user.setUsername(this.username);
        user.setPassword(this.password);
        user.setRole(this.role);
        return user;
    }
}