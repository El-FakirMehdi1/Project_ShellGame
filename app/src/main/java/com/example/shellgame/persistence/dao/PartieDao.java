package com.example.shellgame.persistence.dao;

import com.example.shellgame.model.*;
import java.util.List;

public interface PartieDao {
    long inserer(Partie partie);
    void cloturer(Partie partie);
    void abandonnerEnCours();
    List<Partie> historique(Joueur joueur);
}
