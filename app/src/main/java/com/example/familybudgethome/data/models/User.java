package com.example.familybudgethome.data.models;

import java.io.Serializable;

public class User implements Serializable {
    private int id;
    private String username;
    private String email;
    public Role role;
    private Integer familia_id;

    public User() {
        // Construtor vazio
    }

    public User(int id, String username, String email, Role role, Integer familia_id) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.familia_id = familia_id;
    }

    // Getters e setters para o id
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Getters e setters para o username
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    // Getters e setters para o email
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Getters e setters para o role
    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }


    // Getters e setters para a família
    public Integer getFamiliaId() {
        return familia_id;
    }

    public void setFamiliaId(Integer familia) {
        this.familia_id = familia;
    }
}
