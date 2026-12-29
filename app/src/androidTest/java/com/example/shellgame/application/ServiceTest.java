package com.example.shellgame.application;

import androidx.test.platform.app.InstrumentationRegistry;
import com.example.shellgame.business.ShellGameService;
import com.example.shellgame.model.*;
import org.junit.Test;
import java.util.List;
import java.util.concurrent.FutureTask;
import static org.junit.Assert.*;

public class ServiceTest {
    @Test
    public void parcoursComplet() throws Exception {
        ShellGameApplication app = (ShellGameApplication)
                InstrumentationRegistry.getInstrumentation().getTargetContext().getApplicationContext();
        ShellGameService service = app.getService();
        FutureTask<Void> parcours = new FutureTask<>(() -> {
            Joueur joueur = service.creerJoueur("  Lina  ");
            assertEquals("Lina", joueur.getNom());
            long id = joueur.getId();
            for (Niveau niveau : service.niveaux()) {
                Partie partie = service.demarrer(id);
                assertEquals(niveau.getNiveau(), partie.getNiveau().getNiveau());
                Verre cible = partie.getVerrePiece();
                for (int i = 1; i <= niveau.getNbrRotation(); i++) {
                    assertEquals(i, service.echanger(partie).getOrder());
                }
                service.choisir(partie, cible);
                assertEquals(StatutPartie.GAGNEE, partie.getStatus());
            }
            Partie finale = service.demarrer(id);
            assertEquals(5, finale.getNiveau().getNiveau());
            for (int i = 0; i < finale.getNiveau().getNbrRotation(); i++) service.echanger(finale);
            for (Verre verre : finale.getVerres()) {
                if (verre != finale.getVerrePiece()) {
                    service.choisir(finale, verre);
                    break;
                }
            }
            assertEquals(StatutPartie.PERDUE, finale.getStatus());
            service.abandonner(service.demarrer(id));
            List<Partie> liste = service.historique(id);
            assertEquals(7, liste.size());
            assertEquals(StatutPartie.ABANDONNEE, liste.get(0).getStatus());
            assertEquals(StatutPartie.PERDUE, liste.get(1).getStatus());
            assertEquals(1, liste.get(6).getNiveau().getNiveau());
            assertEquals(1, liste.get(6).getVerrePiece().getTentatives().size());
            Partie interrompue = service.demarrer(id);
            service.echanger(interrompue);
            service.cloreSessionsInterrompues();
            Partie archive = service.historique(id).get(0);
            assertEquals(StatutPartie.ABANDONNEE, archive.getStatus());
            assertEquals(interrompue.getId(), archive.getId());
            assertEquals(5, archive.getJoueur().getNiveauActuel());
            assertEquals(archive.getNiveau().getNbrRotation() - 1, service.rotationsRestantes(archive));
            return null;
        });
        app.getFile().execute(parcours);
        parcours.get();
    }
}
