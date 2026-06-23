package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "users")
public class UserModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Некорректный формат email")
    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 6, max = 255, message = "Пароль должен быть от 6 до 255 символов")
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @NotBlank(message = "Имя пользователя не может быть пустым")
    @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
    @Column(name = "user_name", nullable = false, unique = true, length = 50)
    private String userName;

    @Column(name = "avatar_url", length = 855)
    private String avatarUrl;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<PlaylistModel> playlists = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private RoleModel role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    public UserModel() {}

    public UserModel(String email, String passwordHash, String userName, String avatarUrl, RoleModel role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.userName = userName;
        this.avatarUrl = avatarUrl;
        this.role = role;
        this.createdAt = LocalDateTime.now();
        this.lastLogin = null;
    }

    public UserModel(String email, String passwordHash, String userName, String avatarUrl, List<PlaylistModel> playlists, RoleModel role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.userName = userName;
        this.avatarUrl = avatarUrl;
        this.role = role;
        this.createdAt = LocalDateTime.now();
        this.lastLogin = null;
        this.playlists = playlists;
    }

    public UserModel(int id, LocalDateTime lastLogin, LocalDateTime createdAt, String userName,
                     String avatarUrl, String passwordHash, String email, List<PlaylistModel> playlists, RoleModel role) {
        this.id = id;
        this.lastLogin = lastLogin;
        this.createdAt = createdAt;
        this.userName = userName;
        this.avatarUrl = avatarUrl;
        this.role = role;
        this.passwordHash = passwordHash;
        this.email = email;
        this.playlists = playlists;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public List<PlaylistModel> getPlaylists() { return playlists; }
    public void setPlaylists(List<PlaylistModel> playlists) { this.playlists = playlists; }

    public RoleModel getRole() { return role; }
    public void setRole(RoleModel role) { this.role = role; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public boolean isAdmin() {
        return role != null && role.getId() == 1;
    }

    public boolean isUser() {
        return role != null && role.getId() == 2;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserModel userModel = (UserModel) o;
        return id == userModel.id && Objects.equals(email, userModel.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }
}