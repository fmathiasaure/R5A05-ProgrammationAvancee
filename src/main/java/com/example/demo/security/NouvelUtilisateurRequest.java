package com.example.demo.security;

import com.example.demo.Utilisateur.Role;

/**
 * Corps JSON de POST /auth/utilisateur. Le mot de passe arrive en clair et est hashe avant stockage.
 * equipeId est obligatoire pour un ENTRAINEUR ou un JOUEUR, interdit pour un MODERATEUR.
 */
public record NouvelUtilisateurRequest(String nomUtilisateur, String motDePasse, Role role, Integer equipeId) {
}
