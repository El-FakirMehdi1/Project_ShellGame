package com.example.shellgame.persistence.dao;

public interface TransactionDao {
    void executer(Runnable travail);
}
