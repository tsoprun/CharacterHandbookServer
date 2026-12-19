package hr.algebra.dnd5e.server.model;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Campaign")
@Getter
@Setter
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IDCampaign")
    private Integer id;

    @Column(name="Name")
    private String name;

    @Column(name="JoinCode")
    private String joinCode;

    @ManyToOne
    @JoinColumn(name="AccountID")
    private Account gameMaster;

    @Column(name="CreatedAt", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
