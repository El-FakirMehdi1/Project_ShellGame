package com.example.shellgame.presentation;

import android.content.Intent;
import android.os.SystemClock;
import android.widget.TextView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.shellgame.R;
import com.example.shellgame.application.ShellGameApplication;
import com.example.shellgame.business.ShellGameService;
import com.example.shellgame.model.*;
import com.example.shellgame.presentation.activity.*;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import static org.junit.Assert.*;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

public class InterfaceTest {
    private final ShellGameApplication app = (ShellGameApplication)
            InstrumentationRegistry.getInstrumentation().getTargetContext().getApplicationContext();
    private final ShellGameService service = app.getService();

    private <T> T lire(Callable<T> requete) throws Exception {
        FutureTask<T> lecture = new FutureTask<>(requete);
        app.getFile().execute(lecture);
        return lecture.get(10, TimeUnit.SECONDS);
    }

    private ActivityScenario<JeuActivity> lancer(long id) {
        Intent intent = new Intent(app, JeuActivity.class).putExtra("joueur", id);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return ActivityScenario.launch(intent);
    }

    private void attendre(ActivityScenario<JeuActivity> scenario, int texte) {
        long limite = SystemClock.uptimeMillis() + 20000;
        boolean[] pret = {false};
        while (SystemClock.uptimeMillis() < limite) {
            scenario.onActivity(activity -> {
                TextView consigne = activity.findViewById(R.id.consigne);
                pret[0] = consigne.getText().toString().equals(app.getString(texte));
            });
            if (pret[0]) return;
            SystemClock.sleep(100);
        }
        fail("État de jeu attendu : " + app.getString(texte));
    }

    @Test
    public void creationEtHistoriqueVide() throws Exception {
        try (ActivityScenario<AccueilActivity> ecran = ActivityScenario.launch(AccueilActivity.class)) {
            lire(() -> service.joueurs());
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
            boolean[] existants = {false};
            ecran.onActivity(activity -> existants[0] = activity.findViewById(R.id.nouveau).isShown());
            if (existants[0]) onView(withId(R.id.nouveau)).perform(scrollTo(), click());
            onView(withId(R.id.titre)).check(matches(withText(R.string.titre)));
            onView(withId(R.id.nom)).perform(replaceText("Jade"), closeSoftKeyboard());
            onView(withId(R.id.creer)).perform(scrollTo(), click());
            onView(withId(R.id.jouer)).check(matches(isDisplayed()));
            onView(withId(R.id.historique)).perform(scrollTo(), click());
            onView(withId(R.id.bilan)).check(matches(withText(R.string.vide)));
            onView(withId(R.id.retour)).perform(click());
        }
    }

    @Test
    public void recreationEtChoix() throws Exception {
        long id = lire(() -> service.creerJoueur("Écran").getId());
        try (ActivityScenario<JeuActivity> ecran = lancer(id)) {
            attendre(ecran, R.string.melange);
            ecran.recreate();
            attendre(ecran, R.string.choix);
            onView(withContentDescription(app.getString(R.string.position, 1))).perform(click());
            onView(withId(R.id.rejouer)).check(matches(isDisplayed()));
            Partie resultat = lire(() -> service.historique(id).get(0));
            assertEquals(1, resultat.getJoueur().getParties().size());
            assertEquals(1, resultat.getVerres().get(0).getTentatives().size());
            assertEquals(resultat.getVerrePiece() == resultat.getVerres().get(0)
                    ? StatutPartie.GAGNEE : StatutPartie.PERDUE, resultat.getStatus());
        }
    }

    @Test
    public void quitterPendantIntroduction() throws Exception {
        long id = lire(() -> service.creerJoueur("Interruption").getId());
        try (ActivityScenario<JeuActivity> ecran = lancer(id)) {
            attendre(ecran, R.string.memo);
            onView(withId(R.id.quitter)).perform(click());
        }
        assertEquals(StatutPartie.ABANDONNEE, lire(() -> service.historique(id).get(0).getStatus()));
    }
}
