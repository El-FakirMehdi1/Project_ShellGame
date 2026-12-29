package com.example.shellgame.application;

import android.app.Application;
import com.example.shellgame.business.ShellGameService;
import com.example.shellgame.business.ShellGameServiceImpl;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public final class ShellGameApplication extends Application {
    private ShellGameService service;
    private final Executor file = Executors.newSingleThreadExecutor();

    @Override
    public void onCreate() {
        super.onCreate();
        AppContainer container = new AppContainer(this);
        ShellGameServiceImpl implementation = ShellGameServiceImpl.getInstance();
        implementation.initialize(container.joueurs, container.niveaux, container.parties,
                container.verres, container.rotations, container.tentatives, container.transaction);
        service = implementation;
        // La récupération précède les requêtes des écrans sans bloquer le thread graphique.
        file.execute(() -> {
            try {
                service.cloreSessionsInterrompues();
            } catch (RuntimeException erreur) {
                android.util.Log.e("ShellGame", "Échec de récupération des parties", erreur);
            }
        });
    }

    public ShellGameService getService() {
        return service;
    }

    public Executor getFile() {
        return file;
    }
}
