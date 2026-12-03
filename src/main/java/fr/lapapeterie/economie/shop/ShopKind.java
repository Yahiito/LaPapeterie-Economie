package fr.lapapeterie.economie.shop;

/** Les quatre équipements de magasin. */
public enum ShopKind {
    /** Caisse enregistreuse : le panier, le compte qui encaisse, les employés. */
    CAISSE,
    /** Terminal de paiement par carte, relié à une caisse. */
    TPE,
    /** Monnayeur : paiement en liquide (monnaie rendue), relié à une caisse. */
    MONNAYEUR,
    /** Portique antivol de sortie : sonne si un article n'a pas été payé. */
    PORTIQUE
}
