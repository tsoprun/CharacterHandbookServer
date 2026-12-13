package hr.algebra.dnd5e.server.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Content")
@Getter
@Setter


public class Content {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IDContent")
    private Integer Id;

    @Column(name= "ContentKey")
    private String contentKey;

    @Column(name="SourceKey")
    private String sourceKey;

    @ManyToOne
    @JoinColumn(name="ContentTypeID")
    private ContentType contentType;

    @ManyToOne
    @JoinColumn(name="AccountID")
    private Account account;

    @Column(name = "Name")
    private String name;

    @Column (name = "Data")
    private String data;

    @Column (name = "ImageName")
    private String imageName;

    @Column(name = "updatedAt")
    private LocalDateTime updatedAt;



}
