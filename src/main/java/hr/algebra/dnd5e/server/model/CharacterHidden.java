package hr.algebra.dnd5e.server.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "CharacterHidden")
@Getter
@Setter
public class CharacterHidden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IDCharacterHidden")
    private Integer id;

    @ManyToOne
    @JoinColumn(name="CharacterID")
    private GameCharacter character;

    @Column(name="FieldName")
    private String property;
}
