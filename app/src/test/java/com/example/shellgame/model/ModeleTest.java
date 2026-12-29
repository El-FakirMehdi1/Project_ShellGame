package com.example.shellgame.model;

import org.junit.Test;
import java.util.Arrays;
import java.util.Date;
import static org.junit.Assert.*;

public class ModeleTest {
    private final Joueur joueur = new Joueur("Amine", 1);
    private final Niveau niveau = new Niveau(2, 3, 850, 5, 1);
    private final Partie partie = new Partie(joueur, niveau, new Date(), 2);
    private final Verre a = partie.getVerres().get(0);
    private final Verre b = partie.getVerres().get(1);
    private final Verre c = partie.getVerres().get(2);
    private final Verre externe = new Partie(joueur, niveau, new Date(), 1).getVerres().get(0);

    @Test
    public void cardinalites() {
        assertThrows(IllegalArgumentException.class, () -> niveau.setNbrVerre(1));
        assertThrows(IllegalArgumentException.class, () -> niveau.setNbrVerre(6));
        assertThrows(IllegalStateException.class, () -> niveau.setNbrVerre(4));
        for (int taille = 2; taille <= 5; taille++) {
            Niveau config = new Niveau(1, taille, 500, 3, 1);
            Partie jeu = new Partie(joueur, config, new Date(), taille);
            jeu.valider();
            assertEquals(taille, jeu.getVerres().size());
            assertEquals(taille, jeu.getVerrePiece().getNum());
        }
    }

    @Test
    public void compositionEtCible() {
        assertSame(partie, b.getPartiePiece());
        partie.setVerrePiece(a);
        assertNull(b.getPartiePiece());
        assertThrows(IllegalArgumentException.class, () -> partie.setVerrePiece(externe));
        assertThrows(IllegalArgumentException.class, () -> a.setPartie(externe.getPartie()));
        assertThrows(IllegalArgumentException.class, () -> partie.setVerres(Arrays.asList(a, a, c)));
        assertThrows(UnsupportedOperationException.class, () -> partie.getVerres().clear());
        partie.setVerres(Arrays.asList(c, b, a));
        assertSame(a, partie.getVerrePiece());
        assertSame(a, partie.getVerres().get(2));
    }

    @Test
    public void liensInverses() {
        Joueur autre = new Joueur("Sara", 2);
        Niveau suivant = new Niveau(3, 3, 700, 7, 1);
        partie.setJoueur(autre);
        partie.setNiveau(suivant);
        assertFalse(joueur.getParties().contains(partie));
        assertFalse(niveau.getParties().contains(partie));
        assertSame(partie, autre.getParties().get(0));
        assertSame(partie, suivant.getParties().get(0));
    }

    @Test
    public void rotations() {
        Rotation r = new Rotation(1, a, b);
        assertThrows(IllegalArgumentException.class, () -> new Rotation(2, a, a));
        assertThrows(IllegalArgumentException.class, () -> new Rotation(2, a, externe));
        assertThrows(IllegalArgumentException.class, () -> new Rotation(1, b, c));
        Rotation seconde = new Rotation(2, b, c);
        assertThrows(IllegalArgumentException.class, () -> seconde.setOrder(1));
        r.setVerres(Arrays.asList(b, c));
        assertTrue(a.getRotations().isEmpty());
        assertTrue(c.getRotations().contains(r));
        new Rotation(1, externe, externe.getPartie().getVerres().get(1));
    }

    @Test
    public void tentatives() {
        Tentative essai = new Tentative(1, new Date(), a);
        assertThrows(IllegalArgumentException.class, () -> new Tentative(1, new Date(), b));
        Tentative autre = new Tentative(1, new Date(), externe);
        assertThrows(IllegalArgumentException.class, () -> autre.setVerre(a));
        assertSame(externe, autre.getVerre());
        essai.setVerre(b);
        assertTrue(a.getTentatives().isEmpty());
        assertSame(essai, b.getTentatives().get(0));
    }

    @Test
    public void datesEtConstruction() {
        assertThrows(IllegalStateException.class, () -> new Partie().valider());
        Partie bean = new Partie();
        bean.setNiveau(niveau);
        bean.setJoueur(joueur);
        bean.setDateDebut(new Date());
        bean.setVerrePiece(bean.getVerres().get(0));
        bean.valider();
        Date date = new Date(123);
        partie.setDateDebut(date);
        date.setTime(456);
        partie.getDateDebut().setTime(789);
        assertEquals(123, partie.getDateDebut().getTime());
        assertEquals(StatutPartie.EN_COURS, partie.getStatus());
    }
}
