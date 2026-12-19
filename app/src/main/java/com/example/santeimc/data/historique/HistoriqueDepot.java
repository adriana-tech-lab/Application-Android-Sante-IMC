package com.example.santeimc.data.historique;

import java.util.List;

/**
 * Contrat de stockage de l'historique.
 * Implémenté aujourd'hui par HistoriqueStockage (SharedPreferences) ;
 * une implémentation SQLite (DAO) pourra le remplacer sans toucher à l'interface utilisateur.
 */
public interface HistoriqueDepot {

    void ajouter(MesureImc mesure);

    void supprimerParDate(long date);

    /** Toutes les mesures, de la plus récente à la plus ancienne. */
    List<MesureImc> lister();
}
