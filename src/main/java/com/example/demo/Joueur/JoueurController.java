package com.example.demo.Joueur;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.security.Acces;

/**
 * Moderateur : tous les joueurs, toutes les actions.
 * Entraineur : les joueurs de son equipe, toutes les actions. Il ne peut pas placer un joueur
 *              dans une autre equipe.
 * Joueur     : aucun acces (il passe par /calendrier).
 */
@RestController
public class JoueurController {

    private final JoueurRepository joueurRepository;
    private final Acces acces;

    public JoueurController(JoueurRepository joueurRepository, Acces acces) {
        this.joueurRepository = joueurRepository;
        this.acces = acces;
    }

    // Le moderateur voit tous les joueurs non supprimes, l'entraineur seulement son effectif
    @GetMapping("/joueur")
    @PreAuthorize("hasAnyRole('MODERATEUR', 'ENTRAINEUR')")
    public List<Joueur> tousLesJoueurs() {
        if (acces.estModerateur()) {
            return joueurRepository.findBySupprimeFalse();
        }
        return joueurRepository.findByEquipe_IdAndSupprimeFalse(acces.equipeCourante());
    }

    @GetMapping(value = "/joueur", params = "id")
    @PreAuthorize("hasRole('MODERATEUR') or @acces.entraineLeJoueur(#id)")
    public ResponseEntity<Joueur> unJoueur(@RequestParam Integer id) {
        return ResponseEntity.of(joueurRepository.findById(id));
    }

    // Un entraineur qui ne precise pas d'equipe cree le joueur dans la sienne
    @PostMapping("/joueur")
    @PreAuthorize("hasAnyRole('MODERATEUR', 'ENTRAINEUR')")
    @ResponseStatus(HttpStatus.CREATED)
    public Joueur creerJoueur(@RequestBody Joueur joueur) {
        joueur.setEquipe(acces.equipeAutoriseePourUnJoueur(joueur.getEquipe()));
        return joueurRepository.save(joueur);
    }

    @PutMapping("/joueur")
    @PreAuthorize("hasRole('MODERATEUR') or @acces.entraineLeJoueur(#id)")
    public ResponseEntity<Joueur> remplacerJoueur(@RequestParam Integer id, @RequestBody Joueur nouveau) {
        Optional<Joueur> trouve = joueurRepository.findById(id);
        if (trouve.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Joueur joueur = trouve.get();
        joueur.setNom(nouveau.getNom());
        joueur.setPrenom(nouveau.getPrenom());
        joueur.setDateNaissance(nouveau.getDateNaissance());
        joueur.setTaille(nouveau.getTaille());
        joueur.setPoids(nouveau.getPoids());
        joueur.setPoste(nouveau.getPoste());
        joueur.setNoteMoyenne(nouveau.getNoteMoyenne());
        joueur.setNbMatchsJoues(nouveau.getNbMatchsJoues());
        joueur.setStatut(nouveau.getStatut());
        joueur.setEquipe(acces.equipeAutoriseePourUnJoueur(nouveau.getEquipe()));
        return ResponseEntity.ok(joueurRepository.save(joueur));
    }

    @PatchMapping("/joueur")
    @PreAuthorize("hasRole('MODERATEUR') or @acces.entraineLeJoueur(#id)")
    public ResponseEntity<Joueur> modifierJoueur(@RequestParam Integer id, @RequestBody Joueur modifs) {
        Optional<Joueur> trouve = joueurRepository.findById(id);
        if (trouve.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Joueur joueur = trouve.get();
        if (modifs.getNom() != null) {
            joueur.setNom(modifs.getNom());
        }
        if (modifs.getPrenom() != null) {
            joueur.setPrenom(modifs.getPrenom());
        }
        if (modifs.getDateNaissance() != null) {
            joueur.setDateNaissance(modifs.getDateNaissance());
        }
        if (modifs.getTaille() != null) {
            joueur.setTaille(modifs.getTaille());
        }
        if (modifs.getPoids() != null) {
            joueur.setPoids(modifs.getPoids());
        }
        if (modifs.getPoste() != null) {
            joueur.setPoste(modifs.getPoste());
        }
        if (modifs.getNoteMoyenne() != null) {
            joueur.setNoteMoyenne(modifs.getNoteMoyenne());
        }
        if (modifs.getNbMatchsJoues() != null) {
            joueur.setNbMatchsJoues(modifs.getNbMatchsJoues());
        }
        if (modifs.getStatut() != null) {
            joueur.setStatut(modifs.getStatut());
        }
        if (modifs.getEquipe() != null) {
            joueur.setEquipe(acces.equipeAutoriseePourUnJoueur(modifs.getEquipe()));
        }
        return ResponseEntity.ok(joueurRepository.save(joueur));
    }

    // DELETE : suppression logique. Le joueur reste sur les feuilles de match deja remplies.
    @DeleteMapping("/joueur")
    @PreAuthorize("hasRole('MODERATEUR') or @acces.entraineLeJoueur(#id)")
    public ResponseEntity<Void> supprimerJoueur(@RequestParam Integer id) {
        Optional<Joueur> trouve = joueurRepository.findById(id);
        if (trouve.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Joueur joueur = trouve.get();
        joueur.setSupprime(true);
        joueurRepository.save(joueur);
        return ResponseEntity.noContent().build();
    }
}
