package hr.algebra.dnd5e.server.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;



@Entity
@Table(name = "CampaignMember")
@Getter
@Setter

public class CampaignMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IDCampaignMember")
    private Integer id;

    @ManyToOne
    @JoinColumn(name="CampaignID")
    private Campaign campaign;

    @ManyToOne
    @JoinColumn(name="AccountID")
    private Account account;

    @ManyToOne
    @JoinColumn(name="CharacterID")
    private GameCharacter character;





}
