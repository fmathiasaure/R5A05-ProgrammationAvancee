package com.example.demo.Matchs;

import java.util.List;

/**
 * Calendrier renvoye par GET /calendrier.
 * resultats : matchs joues, du plus recent au plus ancien.
 * aVenir    : matchs programmes, du plus proche au plus lointain.
 * Les matchs annules n'y figurent pas.
 */
public record Calendrier(List<Match> resultats, List<Match> aVenir) {
}
