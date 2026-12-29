package com.example.shellgame.persistence.dao;

import com.example.shellgame.model.*;

public interface RotationDao {
    void inserer(Rotation rotation);
    void charger(Partie partie);
}
