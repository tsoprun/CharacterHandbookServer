package hr.algebra.dnd5e.server.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "CampaignContentMember")
@Getter
@Setter
public class CampaignContentMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IDCampaignContentMember")
    private Integer id;

    @ManyToOne
    @JoinColumn(name="CampaignContentID")
    private CampaignContent campaignContent;

    @ManyToOne
    @JoinColumn(name="AccountID")
    private Account account;

}
