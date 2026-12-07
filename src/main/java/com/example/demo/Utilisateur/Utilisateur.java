package com.example.demo.Utilisateur;

import com.example.demo.Equipe.Equipe;

import jakarta.persistence.*;

/** Compte permettant de se connecter a l'application. */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true)
    private String nomUtilisateur;

    /** Hash BCrypt, jamais le mot de passe en clair. */
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    private Role role;

    /** Equipe d'un entraineur ou d'un joueur. Toujours null pour un moderateur. */
    @ManyToOne
    @JoinColumn(name = "equipe_id")
    private Equipe equipe;

    public Utilisateur() {}

    public Utilisateur(String nomUtilisateur, String motDePasse, Role role) {
        this(nomUtilisateur, motDePasse, role, null);
    }

    public Utilisateur(String nomUtilisateur, String motDePasse, Role role, Equipe equipe) {
        this.nomUtilisateur = nomUtilisateur;
        this.motDePasse = motDePasse;
        this.role = role;
        this.equipe = equipe;
    }

    public Integer getId() { return id; }

    public String getNomUtilisateur() { return nomUtilisateur; }
    public void setNomUtilisateur(String nomUtilisateur) { this.nomUtilisateur = nomUtilisateur; }

    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Equipe getEquipe() { return equipe; }
    public void setEquipe(Equipe equipe) { this.equipe = equipe; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utilisateur other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return Utilisateur.class.hashCode();
    }

    // Le hash du mot de passe n'apparait volontairement pas
    @Override
    public String toString() {
        return "Utilisateur{id=" + id
                + ", nomUtilisateur='" + nomUtilisateur + '\''
                + ", role=" + role
                + ", equipeId=" + (equipe != null ? equipe.getId() : null)
                + '}';
    }
}
