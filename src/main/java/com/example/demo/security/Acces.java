package com.example.demo.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.example.demo.Equipe.Equipe;
import com.example.demo.Feuille.FeuilleMatchRepository;
import com.example.demo.Joueur.JoueurRepository;
import com.example.demo.Matchs.MatchRepository;
import com.example.demo.Utilisateur.Role;
import com.example.demo.Utilisateur.Utilisateur;
import com.example.demo.Utilisateur.UtilisateurRepository;

/**
 * Regles d'acces liees a l'equipe de l'utilisateur connecte.
 * Utilise dans les annotations, par exemple :
 *   @PreAuthorize("hasRole('MODERATEUR') or @acces.entraine(#id)")
 * Le moderateur passe toujours par hasRole('MODERATEUR') : ces methodes ne concernent
 * que les entraineurs et les joueurs.
 */
@Component("acces")
public class Acces {

    private final UtilisateurRepository utilisateurRepository;
    private final JoueurRepository joueurRepository;
    private final MatchRepository matchRepository;
    private final FeuilleMatchRepository feuilleRepository;

    public Acces(UtilisateurRepository utilisateurRepository,
                 JoueurRepository joueurRepository,
                 MatchRepository matchRepository,
                 FeuilleMatchRepository feuilleRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.joueurRepository = joueurRepository;
        this.matchRepository = matchRepository;
        this.feuilleRepository = feuilleRepository;
    }

    // ---------------------------------------------------------------- qui est connecte

    public Utilisateur utilisateurCourant() {
        Authentication authentification = SecurityContextHolder.getContext().getAuthentication();
        if (authentification == null) {
            throw new AccessDeniedException("Aucun utilisateur connecte.");
        }
        return utilisateurRepository.findByNomUtilisateur(authentification.getName())
                .orElseThrow(() -> new AccessDeniedException("Utilisateur inconnu."));
    }

    public boolean estModerateur() {
        return utilisateurCourant().getRole() == Role.MODERATEUR;
    }

    /** Id de l'equipe de l'entraineur ou du joueur connecte, null pour un moderateur. */
    public Integer equipeCourante() {
        Equipe equipe = utilisateurCourant().getEquipe();
        return equipe != null ? equipe.getId() : null;
    }

    // ---------------------------------------------------------------- regles

    /** L'utilisateur connecte est l'entraineur de cette equipe. */
    public boolean entraine(Integer equipeId) {
        Utilisateur utilisateur = utilisateurCourant();
        return utilisateur.getRole() == Role.ENTRAINEUR
                && equipeId != null
                && utilisateur.getEquipe() != null
                && equipeId.equals(utilisateur.getEquipe().getId());
    }

    /** L'utilisateur connecte entraine l'equipe de ce joueur. */
    public boolean entraineLeJoueur(Integer joueurId) {
        return joueurRepository.findById(joueurId)
                .map(joueur -> joueur.getEquipe() != null && entraine(joueur.getEquipe().getId()))
                .orElse(false);
    }

    /** L'utilisateur connecte entraine l'equipe a laquelle appartient cette feuille de match. */
    public boolean entraineLEquipeDeLaFeuille(Integer feuilleId) {
        return feuilleRepository.findById(feuilleId)
                .map(feuille -> entraine(feuille.getEquipe().getId()))
                .orElse(false);
    }

    /** L'equipe de l'entraineur ou du joueur connecte dispute ce match. */
    public boolean joueLeMatch(Integer matchId) {
        Integer equipeId = equipeCourante();
        if (equipeId == null) {
            return false;
        }
        return matchRepository.findById(matchId)
                .map(match -> equipeId.equals(match.getEquipe1().getId())
                        || equipeId.equals(match.getEquipe2().getId()))
                .orElse(false);
    }

    /**
     * L'equipe a donner a un joueur cree ou modifie.
     * Le moderateur choisit librement. L'entraineur ne peut placer un joueur que dans sa propre
     * equipe : sans equipe precisee, c'est la sienne ; une autre equipe est refusee (403).
     */
    public Equipe equipeAutoriseePourUnJoueur(Equipe demandee) {
        Utilisateur utilisateur = utilisateurCourant();
        if (utilisateur.getRole() == Role.MODERATEUR) {
            return demandee;
        }
        Equipe sienne = utilisateur.getEquipe();
        if (demandee != null && demandee.getId() != null && !demandee.getId().equals(sienne.getId())) {
            throw new AccessDeniedException("Un entraineur ne peut placer un joueur que dans sa propre equipe.");
        }
        return sienne;
    }
}
