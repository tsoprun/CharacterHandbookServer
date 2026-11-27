package hr.algebra.dnd5e.server.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Account")
@Getter
@Setter

public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name= "IDAccount")
    private Integer id;

    @Column(name="Email")
    private String email;

    @Column(name="PasswordHash")
    private String passwordHash;

    @Column(name="Username")
    private String username;

    @Column(name = "Role", insertable = false)
    private String role;

    @Column(name="CreatedAt", insertable = false, updatable = false)
    private LocalDateTime createdAt;


}
