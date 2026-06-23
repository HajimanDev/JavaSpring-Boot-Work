package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.Objects;

@Entity
@Table(name = "lyrics")
public class LyricModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Название текста не может быть пустым")
    @Size(min = 1, max = 200, message = "Название текста должно быть от 1 до 200 символов")
    @Column(name = "name_text", nullable = false, length = 200)
    private String nameText;

    @NotBlank(message = "Текст не может быть пустым")
    @Size(max = 10000, message = "Текст не может превышать 10000 символов")
    @Column(name = "text", nullable = false, length = 10000)
    private String text;

    @Column(name = "language", length = 50)
    private String language;

    @NotBlank(message = "Имя артиста не может быть пустым")
    @Size(min = 1, max = 150, message = "Имя артиста должно быть от 1 до 150 символов")
    @Column(name = "artist_name", nullable = false, length = 150)
    private String artistName;

    @OneToOne(mappedBy = "lyric")
    private TrackModel track;

    public LyricModel() {}

    public LyricModel(String nameText, String text, String language, String artistName, TrackModel track) {
        this.nameText = nameText;
        this.text = text;
        this.language = language;
        this.artistName = artistName;
        this.track = track;
    }

    public LyricModel(int id, String nameText, String text, String language, String artistName, TrackModel track) {
        this.id = id;
        this.nameText = nameText;
        this.text = text;
        this.language = language;
        this.artistName = artistName;
        this.track = track;
    }

    public LyricModel(String nameText, String text, String language, String artistName) {
        this.nameText = nameText;
        this.text = text;
        this.language = language;
        this.artistName = artistName;
        this.track = null;
    }

    public LyricModel(int id, String nameText, String text, String language, String artistName) {
        this.id = id;
        this.nameText = nameText;
        this.text = text;
        this.language = language;
        this.artistName = artistName;
        this.track = null;
    }



    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNameText() { return nameText; }
    public void setNameText(String nameText) { this.nameText = nameText; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    public TrackModel getTrack(){
        return track;
    }

    public void setTrack(TrackModel track){
        this.track = track;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        LyricModel that = (LyricModel) o;
        return id == that.id && Objects.equals(nameText, that.nameText);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, nameText);
    }
}