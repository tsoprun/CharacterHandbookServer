package hr.algebra.dnd5e.server.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "RefreshToken")
@Getter
@Setter

public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IdRefreshToken")
    private Integer id;

    @ManyToOne
    @JoinColumn(name="AccountID")
    private Account account;

    @Column(name="TokenHash")
    private String tokenHash;

    @Column(name="ExpiresAt")
    private LocalDateTime expiresAt;

    @Column(name="CreatedAt", insertable = false, updatable = false)
    private LocalDateTime createdAt;

}
