package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "popular_tracks")
public class PopularTrackModel {

    public static final String PERIOD_WEEKLY = "Еженедельно";
    public static final String PERIOD_MONTHLY = "Ежемесячно";
    public static final String PERIOD_YEARLY = "Ежегодно";
    public static final String PERIOD_ALL_TIME = "За все время";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @OneToOne
    @JoinColumn(name = "track_id")
    private TrackModel track;

    @Min(value = 1, message = "Позиция должна быть больше 0")
    @Max(value = 1000, message = "Позиция не может быть больше 1000")
    @Column(name = "position", nullable = false)
    private int position;

    @NotBlank(message = "Период не может быть пустым")
    @Pattern(regexp = "^(Еженедельно|Ежемесячно|Ежегодно|За все время)$",
            message = "Период должен быть одним из: Еженедельно, Ежемесячно, Ежегодно, За все время")
    @Column(name = "period", nullable = false, length = 50)
    private String period;

    @Column(name = "calculated_at", nullable = false)
    private LocalDateTime calculatedAt;


    public PopularTrackModel() {}

    public PopularTrackModel(TrackModel track, int position ) {
        this.track = track;
        this.position = position;
        this.period = PERIOD_WEEKLY;
        this.calculatedAt = LocalDateTime.now();
    }

    public PopularTrackModel(TrackModel track, int position, String period) {
        this.track = track;
        this.position = position;
        this.period = period;
        this.calculatedAt = LocalDateTime.now();
    }

    public PopularTrackModel(int id, TrackModel track, int position,
                             String period, LocalDateTime calculatedAt) {
        this.id = id;
        this.track = track;
        this.position = position;
        this.period = period;
        this.calculatedAt = calculatedAt;
    }

    public PopularTrackModel( int position ) {
        this.track = null;
        this.position = position;
        this.period = PERIOD_WEEKLY;
        this.calculatedAt = LocalDateTime.now();
    }

    public PopularTrackModel( int position, String period) {
        this.track = null;
        this.position = position;
        this.period = period;
        this.calculatedAt = LocalDateTime.now();
    }

    public PopularTrackModel(int id, int position,
                             String period, LocalDateTime calculatedAt) {
        this.id = id;
        this.track = null;
        this.position = position;
        this.period = period;
        this.calculatedAt = calculatedAt;
    }


    @PrePersist
    protected void onCreate() {
        calculatedAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public TrackModel getTrack(){
        return  track;
    }

    public void setTrack(TrackModel track){
        this.track = track;
    }

    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }

    public String getMedal() {
        switch (position) {
            case 1: return "Первое место";
            case 2: return "Второе место";
            case 3: return "Третье место";
            default: return position + " место";
        }
    }
}