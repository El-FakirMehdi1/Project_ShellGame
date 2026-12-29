package com.example.shellgame.persistence.dao;

import com.example.shellgame.model.*;
import java.util.List;

public interface JoueurDao {
    long inserer(Joueur joueur);
    List<Joueur> tous();
    Joueur trouver(long id);
    void actualiser(Joueur joueur);
}
