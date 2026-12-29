package com.example.shellgame.model;

import java.util.*;

public class Tentative {
    private Long id;
    private int numero;
    private Date date;

    private Verre verre;

    public Tentative() {
    }

    public Tentative(int numero, Date date, Verre verre) {
        setNumero(numero);
        setDate(date);
        setVerre(verre);
    }

    public Verre getVerre() {
        return verre;
    }

    public void setVerre(Verre verre) {
        if (numero < 1 || date == null) {
            throw new IllegalStateException("Numéro et date requis");
        }
        verifierNumero(verre, numero);
        if (this.verre == verre) return;
        if (this.verre != null) this.verre.retirerTentative(this);
        this.verre = verre;
        verre.ajouterTentative(this);
    }

    private void verifierNumero(Verre choix, int valeur) {
        choix.getPartie().valider();
        for (Verre candidat : choix.getPartie().getVerres()) {
            for (Tentative autre : candidat.getTentatives()) {
                if (autre != this && autre.numero == valeur) {
                    throw new IllegalArgumentException("Numéro déjà utilisé dans la partie");
                }
            }
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if (numero < 1) {
            throw new IllegalArgumentException("Valeur invalide : numero");
        }
        if (verre != null) verifierNumero(verre, numero);
        this.numero = numero;
    }

    public Date getDate() {
        return date == null ? null : new Date(date.getTime());
    }

    public void setDate(Date date) {
        this.date = new Date(date.getTime());
    }
}
