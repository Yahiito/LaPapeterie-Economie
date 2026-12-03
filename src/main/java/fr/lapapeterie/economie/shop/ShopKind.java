package fr.lapapeterie.economie.shop;

/** Les équipements de magasin. */
@SuppressWarnings("unused")
public enum ShopKind {
    /** Caisse enregistreuse : le panier, le compte qui encaisse, les employés. */
    CAISSE,
    /** Caisse avec TPE intégré : le client paie par carte directement sur la caisse. */
    CAISSE_TPE,
    /** Terminal de paiement par carte, relié à une caisse. */
    TPE,
    /** Monnayeur : paiement en liquide (monnaie rendue), relié à une caisse. */
    MONNAYEUR,
    /** Portique antivol de sortie : sonne si un article n'a pas été payé. */
    PORTIQUE;

    /** Caisse (avec ou sans TPE intégré). */
    public boolean caisse() {
        return this == CAISSE || this == CAISSE_TPE;
    }
}
