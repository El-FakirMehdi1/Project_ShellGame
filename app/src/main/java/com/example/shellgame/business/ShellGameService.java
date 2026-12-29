package com.example.shellgame.business;

import com.example.shellgame.model.*;
import java.util.List;

public interface ShellGameService {
    void cloreSessionsInterrompues();
    List<Joueur> joueurs();
    Joueur creerJoueur(String nom);
    List<Niveau> niveaux();
    Partie demarrer(long joueurId);
    int rotationsRestantes(Partie partie);
    int tentativesRestantes(Partie partie);
    Rotation echanger(Partie partie);
    Tentative choisir(Partie partie, Verre verre);
    void abandonner(Partie partie);
    List<Partie> historique(long joueurId);
}
