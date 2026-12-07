package com.example.demo.Utilisateur;

/**
 * Role d'un utilisateur. Spring Security le voit sous la forme ROLE_MODERATEUR, ROLE_ENTRAINEUR, ROLE_JOUEUR.
 *  - MODERATEUR : tous les droits.
 *  - ENTRAINEUR : consulte et gere sa propre equipe (equipe, joueurs, feuilles de match).
 *  - JOUEUR     : consulte le calendrier de son equipe (resultats et matchs a venir).
 */
public enum Role {
    MODERATEUR,
    ENTRAINEUR,
    JOUEUR;

    /** Les entraineurs et les joueurs sont rattaches a une equipe, pas les moderateurs. */
    public boolean exigeUneEquipe() {
        return this != MODERATEUR;
    }
}
