package com.example.shellgame.business;

import com.example.shellgame.model.*;
import com.example.shellgame.persistence.dao.*;
import java.util.*;

public final class ShellGameServiceImpl implements ShellGameService {
    private static class Holder {
        private static final ShellGameServiceImpl INSTANCE = new ShellGameServiceImpl();
    }

    private final Random hasard = new Random();
    private JoueurDao joueurs;
    private NiveauDao niveaux;
    private PartieDao parties;
    private VerreDao verres;
    private RotationDao rotations;
    private TentativeDao tentatives;
    private TransactionDao transaction;

    private ShellGameServiceImpl() {
    }

    public static ShellGameServiceImpl getInstance() {
        return Holder.INSTANCE;
    }

    public void initialize(JoueurDao joueurs, NiveauDao niveaux, PartieDao parties, VerreDao verres,
                           RotationDao rotations, TentativeDao tentatives, TransactionDao transaction) {
        this.joueurs = joueurs;
        this.niveaux = niveaux;
        this.parties = parties;
        this.verres = verres;
        this.rotations = rotations;
        this.tentatives = tentatives;
        this.transaction = transaction;
    }

    @Override
    public void cloreSessionsInterrompues() {
        parties.abandonnerEnCours();
    }

    @Override
    public List<Joueur> joueurs() {
        return joueurs.tous();
    }

    @Override
    public Joueur creerJoueur(String nom) {
        if (nom == null || nom.trim().isEmpty()) throw new IllegalArgumentException("Nom requis");
        Joueur joueur = new Joueur(nom.trim(), niveaux().get(0).getNiveau());
        joueur.setId(joueurs.inserer(joueur));
        return joueur;
    }

    @Override
    public List<Niveau> niveaux() {
        return niveaux.tous();
    }

    @Override
    public Partie demarrer(long joueurId) {
        Joueur joueur = joueurs.trouver(joueurId);
        Niveau niveau = niveaux().get(joueur.getNiveauActuel() - 1);
        Partie partie = new Partie(joueur, niveau, new Date(), 1 + hasard.nextInt(niveau.getNbrVerre()));
        transaction.executer(() -> {
            partie.setId(parties.inserer(partie));
            for (Verre verre : partie.getVerres()) verres.inserer(verre);
        });
        return partie;
    }

    private void exigerEnCours(Partie partie) {
        if (partie.getStatus() != StatutPartie.EN_COURS) {
            throw new IllegalStateException("Partie terminée");
        }
    }

    @Override
    public int rotationsRestantes(Partie partie) {
        return partie.getNiveau().getNbrRotation() - nombreRotations(partie);
    }

    @Override
    public int tentativesRestantes(Partie partie) {
        return partie.getNiveau().getNbrTentative() - nombreTentatives(partie);
    }

    private static int nombreRotations(Partie partie) {
        int total = 0;
        for (Verre verre : partie.getVerres()) total += verre.getRotations().size();
        return total / 2;
    }

    public static int nombreTentatives(Partie partie) {
        int total = 0;
        for (Verre verre : partie.getVerres()) total += verre.getTentatives().size();
        return total;
    }

    @Override
    public Rotation echanger(Partie partie) {
        exigerEnCours(partie);
        int ordre = nombreRotations(partie) + 1;
        if (ordre > partie.getNiveau().getNbrRotation()) throw new IllegalStateException("Mélange terminé");
        List<Verre> positions = new ArrayList<>(partie.getVerres());
        int a = hasard.nextInt(positions.size());
        int b = hasard.nextInt(positions.size() - 1);
        if (b >= a) b++;
        Rotation rotation = new Rotation(ordre, positions.get(a), positions.get(b));
        rotations.inserer(rotation);
        Collections.swap(positions, a, b);
        partie.setVerres(positions);
        return rotation;
    }

    @Override
    public Tentative choisir(Partie partie, Verre verre) {
        exigerEnCours(partie);
        if (!partie.getVerres().contains(verre)) throw new IllegalArgumentException("Verre extérieur");
        if (nombreRotations(partie) != partie.getNiveau().getNbrRotation()) {
            throw new IllegalStateException("Mélange incomplet");
        }
        int numero = nombreTentatives(partie) + 1;
        Tentative essai = new Tentative(numero, new Date(), verre);
        StatutPartie resultat = resultat(partie, essai);
        Joueur joueur = partie.getJoueur();
        int ancien = joueur.getNiveauActuel();
        try {
            transaction.executer(() -> {
                essai.setId(tentatives.inserer(essai));
                if (resultat != StatutPartie.EN_COURS) {
                    partie.setStatus(resultat);
                    parties.cloturer(partie);
                    if (resultat == StatutPartie.GAGNEE && ancien < niveaux().size()) {
                        joueur.setNiveauActuel(ancien + 1);
                        joueurs.actualiser(joueur);
                    }
                }
            });
        } catch (RuntimeException erreur) {
            partie.setStatus(StatutPartie.EN_COURS);
            joueur.setNiveauActuel(ancien);
            throw erreur;
        }
        return essai;
    }

    static StatutPartie resultat(Partie partie, Tentative essai) {
        if (essai.getVerre() == partie.getVerrePiece()) return StatutPartie.GAGNEE;
        if (essai.getNumero() >= partie.getNiveau().getNbrTentative()) return StatutPartie.PERDUE;
        return StatutPartie.EN_COURS;
    }

    @Override
    public void abandonner(Partie partie) {
        if (partie.getStatus() == StatutPartie.EN_COURS) {
            partie.setStatus(StatutPartie.ABANDONNEE);
            parties.cloturer(partie);
        }
    }

    @Override
    public List<Partie> historique(long joueurId) {
        List<Partie> historique = parties.historique(joueurs.trouver(joueurId));
        for (Partie partie : historique) {
            verres.chargerOrdre(partie);
            rotations.charger(partie);
            tentatives.charger(partie);
        }
        return historique;
    }
}
