package com.example.demo.Equipe;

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
 * Moderateur : toutes les equipes, toutes les actions.
 * Entraineur : sa propre equipe uniquement, consultation et modification (pas la suppression).
 * Joueur     : aucun acces (il passe par /calendrier).
 */
@RestController
public class EquipeController {

    private final EquipeRepository equipeRepository;
    private final Acces acces;

    public EquipeController(EquipeRepository equipeRepository, Acces acces) {
        this.equipeRepository = equipeRepository;
        this.acces = acces;
    }

    // Le moderateur voit toutes les equipes non supprimees, l'entraineur seulement la sienne
    @GetMapping("/equipe")
    @PreAuthorize("hasAnyRole('MODERATEUR', 'ENTRAINEUR')")
    public List<Equipe> tousLesEquipes() {
        if (acces.estModerateur()) {
            return equipeRepository.findBySupprimeFalse();
        }
        return equipeRepository.findById(acces.equipeCourante())
                .filter(equipe -> !equipe.estSupprime())
                .map(List::of)
                .orElse(List.of());
    }

    @GetMapping(value = "/equipe", params = "id")
    @PreAuthorize("hasRole('MODERATEUR') or @acces.entraine(#id)")
    public ResponseEntity<Equipe> unEquipe(@RequestParam Integer id) {
        return ResponseEntity.of(equipeRepository.findById(id));
    }

    @PostMapping("/equipe")
    @PreAuthorize("hasRole('MODERATEUR')")
    @ResponseStatus(HttpStatus.CREATED)
    public Equipe creerEquipe(@RequestBody Equipe equipe) {
        return equipeRepository.save(equipe);
    }

    // PUT : remplace le nom et la ville. Les compteurs victoires / egalites / defaites ne sont
    // pas modifiables : ils sont recalcules a partir des matchs joues.
    @PutMapping("/equipe")
    @PreAuthorize("hasRole('MODERATEUR') or @acces.entraine(#id)")
    public ResponseEntity<Equipe> remplacerEquipe(@RequestParam Integer id, @RequestBody Equipe nouvelle) {
        Optional<Equipe> trouve = equipeRepository.findById(id);
        if (trouve.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Equipe equipe = trouve.get();
        equipe.setNom(nouvelle.getNom());
        equipe.setVille(nouvelle.getVille());
        return ResponseEntity.ok(equipeRepository.save(equipe));
    }

    // PATCH : ne modifie que le nom et / ou la ville presents dans le JSON
    @PatchMapping("/equipe")
    @PreAuthorize("hasRole('MODERATEUR') or @acces.entraine(#id)")
    public ResponseEntity<Equipe> modifierEquipe(@RequestParam Integer id, @RequestBody Equipe modifs) {
        Optional<Equipe> trouve = equipeRepository.findById(id);
        if (trouve.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Equipe equipe = trouve.get();
        if (modifs.getNom() != null) {
            equipe.setNom(modifs.getNom());
        }
        if (modifs.getVille() != null) {
            equipe.setVille(modifs.getVille());
        }
        return ResponseEntity.ok(equipeRepository.save(equipe));
    }

    // DELETE : suppression logique, reservee au moderateur
    @DeleteMapping("/equipe")
    @PreAuthorize("hasRole('MODERATEUR')")
    public ResponseEntity<Void> supprimerEquipe(@RequestParam Integer id) {
        Optional<Equipe> trouve = equipeRepository.findById(id);
        if (trouve.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Equipe equipe = trouve.get();
        equipe.setSupprime(true);
        equipeRepository.save(equipe);
        return ResponseEntity.noContent().build();
    }
}
