package hr.algebra.dnd5e.server.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "ContentType")
@Getter
@Setter

public class ContentType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IDContentType")
    private Integer Id;

    @Column(name="Name")
    private String name;

}
