package com.example.shellgame.presentation.activity;

import android.os.Bundle;
import com.example.shellgame.model.*;
import com.example.shellgame.presentation.action.*;

import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.shellgame.R;
import com.example.shellgame.application.ShellGameApplication;
import com.example.shellgame.business.ShellGameService;
import java.util.concurrent.Executor;

abstract class Controleur extends AppCompatActivity {
    static final String JOUEUR = "joueur";
    ShellGameService service;
    Executor file;
    private int generation;

    @Override
    protected void onCreate(Bundle etat) {
        super.onCreate(etat);
        ShellGameApplication app = (ShellGameApplication) getApplicationContext();
        service = app.getService();
        file = app.getFile();
    }

    @Override
    protected void onStop() {
        generation++;
        super.onStop();
    }

    // Une réponse destinée à un écran arrêté ne doit jamais relancer son animation.
    void executer(Runnable travail, Runnable suite) {
        int version = generation;
        file.execute(() -> {
            try {
                travail.run();
                runOnUiThread(() -> {
                    if (generation == version && !isFinishing() && !isDestroyed()) suite.run();
                });
            } catch (RuntimeException erreur) {
                Log.e("ShellGame", "Opération impossible", erreur);
                runOnUiThread(() -> {
                    if (version == generation && !isDestroyed()) {
                        Toast.makeText(this, R.string.erreur, Toast.LENGTH_LONG).show();
                        finish();
                    }
                });
            }
        });
    }
}
