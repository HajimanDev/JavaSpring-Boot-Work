package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "user_for_activ")
public class UserForActivModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Email не может быть пустым")
    @Email(message = "Некорректный формат email")
    @Column(name = "activ_email", nullable = false, unique = true, length = 100)
    private String activEmail;

    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 6, max = 255, message = "Пароль должен быть от 6 до 255 символов")
    @Column(name = "activ_password_hash", nullable = false, length = 255)
    private String activPasswordHash;

    @OneToMany(mappedBy = "userForActiv", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<UserActivityModel> userActivity = new ArrayList<>();

    @NotBlank(message = "Имя пользователя не может быть пустым")
    @Size(min = 3, max = 50, message = "Имя пользователя должно быть от 3 до 50 символов")
    @Column(name = "activ_username", nullable = false, unique = true, length = 50)
    private String activUsername;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;

    public UserForActivModel() {}

    public UserForActivModel(String activEmail, String activPasswordHash, String activUsername, List<UserActivityModel> userActivity) {
        this.activEmail = activEmail;
        this.activPasswordHash = activPasswordHash;
        this.activUsername = activUsername;
        this.createdAt = LocalDateTime.now();
        this.userActivity = userActivity;
        this.lastLogin = null;
    }

    public UserForActivModel(int id, String activEmail, String activPasswordHash,
                             String activUsername, List<UserActivityModel> userActivity, LocalDateTime createdAt, LocalDateTime lastLogin) {
        this.id = id;
        this.activEmail = activEmail;
        this.activPasswordHash = activPasswordHash;
        this.activUsername = activUsername;
        this.userActivity = userActivity;
        this.createdAt = createdAt;
        this.lastLogin = lastLogin;
    }

    public UserForActivModel(String trim, String trim1, String trim2) {
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getActivEmail() { return activEmail; }
    public void setActivEmail(String activEmail) { this.activEmail = activEmail; }

    public String getActivPasswordHash() { return activPasswordHash; }
    public void setActivPasswordHash(String activPasswordHash) { this.activPasswordHash = activPasswordHash; }

    public String getActivUsername() { return activUsername; }
    public void setActivUsername(String activUsername) { this.activUsername = activUsername; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    public List<UserActivityModel> getUserActivity() {
        return userActivity;
    }

    public void setUserActivity(List<UserActivityModel> userActivity) {
        this.userActivity = userActivity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserForActivModel that = (UserForActivModel) o;
        return id == that.id && Objects.equals(activEmail, that.activEmail);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, activEmail);
    }
}