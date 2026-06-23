package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_activities")
public class UserActivityModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    @JoinColumn(name = "userForActive_id", nullable = false)
    private UserForActivModel userForActiv;

    @ManyToOne
    @JoinColumn(name = "track_id", nullable = false)
    private TrackModel track;

    @Column(name = "listened_at", nullable = false)
    private LocalDateTime listenedAt;

    @DecimalMin(value = "0.0", message = "Прослушанные секунды не могут быть отрицательными")
    @DecimalMax(value = "3600.0", message = "Прослушанные секунды не могут превышать 3600")
    @Column(name = "listened_seconds", nullable = false)
    private double listenedSeconds;



    public UserActivityModel() {}

    public UserActivityModel(UserForActivModel userForActiv, TrackModel track, double listenedSeconds) {
        this.userForActiv = userForActiv;
        this.track = track;
        this.listenedAt = LocalDateTime.now();
        this.listenedSeconds = listenedSeconds;
    }

    public UserActivityModel(int id, UserForActivModel userForActiv, TrackModel track,
                             LocalDateTime listenedAt, double listenedSeconds) {
        this.id = id;
        this.userForActiv = userForActiv;
        this.track = track;
        this.listenedAt = listenedAt;
        this.listenedSeconds = listenedSeconds;
    }


    public UserActivityModel(TrackModel track, double listenedSeconds) {
        this.track = track;
        this.listenedSeconds = listenedSeconds;
        this.listenedAt = LocalDateTime.now();
    }

    public UserActivityModel(UserModel user, TrackModel track, double listenedSeconds) {
        // Временно используем заглушку для userForActiv
        this.track = track;
        this.listenedSeconds = listenedSeconds;
        this.listenedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        listenedAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public UserForActivModel getUserForActiv(){
        return userForActiv;
    }

    public void setUserForActiv(UserForActivModel userForActiv){
        this.userForActiv = userForActiv;
    }

    public TrackModel getTrack(){
        return  track;
    }

    public void setTrack(TrackModel track){
        this.track = track;
    }

    public LocalDateTime getListenedAt() { return listenedAt; }
    public void setListenedAt(LocalDateTime listenedAt) { this.listenedAt = listenedAt; }

    public double getListenedSeconds() { return listenedSeconds; }
    public void setListenedSeconds(double listenedSeconds) { this.listenedSeconds = listenedSeconds; }

    public boolean isFullyListened(double trackDuration) {
        return listenedSeconds >= trackDuration;
    }

    public double getListeningPercentage(double trackDuration) {
        if (trackDuration <= 0) return 0;
        return (listenedSeconds / trackDuration) * 100;
    }
}