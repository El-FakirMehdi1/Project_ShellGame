package com.example.shellgame.business;

import com.example.shellgame.model.*;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReglesTest {
    private final Partie jeu = new Partie(new Joueur("Test", 1),
            new Niveau(1, 2, 1000, 3, 2), new Date(), 1);

    @Test
    public void gagnerAuDernierEssai() {
        Tentative erreur = new Tentative(1, new Date(), jeu.getVerres().get(1));
        assertEquals(StatutPartie.EN_COURS, ShellGameServiceImpl.resultat(jeu, erreur));
        Tentative correct = new Tentative(2, new Date(), jeu.getVerrePiece());
        assertEquals(StatutPartie.GAGNEE, ShellGameServiceImpl.resultat(jeu, correct));
    }

    @Test
    public void memeVerreDeuxFois() {
        Verre mauvais = jeu.getVerres().get(1);
        new Tentative(1, new Date(), mauvais);
        Tentative dernier = new Tentative(2, new Date(), mauvais);
        assertEquals(StatutPartie.PERDUE, ShellGameServiceImpl.resultat(jeu, dernier));
        assertEquals(2, ShellGameServiceImpl.nombreTentatives(jeu));
    }

    @Test
    public void singletonEtBlocage() {
        ShellGameService service = ShellGameServiceImpl.getInstance();
        assertSame(service, ShellGameServiceImpl.getInstance());
        assertThrows(IllegalArgumentException.class, () -> service.creerJoueur("  "));
        assertThrows(IllegalStateException.class, () -> service.choisir(jeu, jeu.getVerrePiece()));
        jeu.setStatus(StatutPartie.ABANDONNEE);
        assertThrows(IllegalStateException.class, () -> service.echanger(jeu));
    }
}
