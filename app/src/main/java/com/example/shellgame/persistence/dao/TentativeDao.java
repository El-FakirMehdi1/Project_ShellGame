package com.example.shellgame.persistence.dao;

import com.example.shellgame.model.*;

public interface TentativeDao {
    long inserer(Tentative tentative);
    void charger(Partie partie);
}
