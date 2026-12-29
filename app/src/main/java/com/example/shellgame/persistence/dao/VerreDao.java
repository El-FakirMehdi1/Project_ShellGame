package com.example.shellgame.persistence.dao;

import com.example.shellgame.model.*;

public interface VerreDao {
    void inserer(Verre verre);
    void chargerOrdre(Partie partie);
}
