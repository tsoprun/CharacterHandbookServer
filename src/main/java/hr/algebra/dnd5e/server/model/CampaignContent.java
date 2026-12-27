package hr.algebra.dnd5e.server.model;


import jakarta.persistence.*;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(name = "CampaignContent")
@Getter
@Setter
public class CampaignContent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IDCampaignContent")
    private Integer id;

    @ManyToOne
    @JoinColumn(name="CampaignID")
    private Campaign campaign;

    @ManyToOne
    @JoinColumn(name="ContentID")
    private Content content;

    @ManyToOne
    @JoinColumn(name="AccountID")
    private Account sharedBy;

    @Column(name="SharedWithAll")
    private boolean sharedWithAll;

    @Column(name="SharedAt")
    private LocalDateTime sharedAt;

    @PrePersist
    void onShare() {
        sharedAt = LocalDateTime.now(ZoneId.of("Europe/Zagreb"));
    }


}
