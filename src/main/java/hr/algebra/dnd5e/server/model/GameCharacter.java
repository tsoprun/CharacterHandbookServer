package hr.algebra.dnd5e.server.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.aspectj.weaver.IClassFileProvider;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "Character")
@Getter
@Setter

public class GameCharacter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IDCharacter")
    private Integer id;

    @Column(name="CharacterKey")
    private String characterKey;

    @ManyToOne
    @JoinColumn(name="AccountID")
    private Account account;

    @Column (name = "Name")
    private String name;

    @Column (name = "Race")
    private String race;

    @Column (name = "Class")
    private String characterClass;

    @Column (name = "Level")
    private Integer level;

    @Column (name = "Data")
    private String data;

    @Column (name = "ImageName")
    private String imageName;

    @Column (name = "ActiveDevice")
    private String activeDevice;

    @Column (name = "UpdatedAt")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void updateCurrentTime() {
        updatedAt = LocalDateTime.now(ZoneId.of("Europe/Zagreb"));
    }


}
