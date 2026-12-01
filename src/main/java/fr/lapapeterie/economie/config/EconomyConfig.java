package fr.lapapeterie.economie.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Configuration serveur : {@code <monde>/serverconfig/lapapeterie_economie-server.toml}.
 */
public final class EconomyConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue STARTING_BALANCE;
    public static final ForgeConfigSpec.DoubleValue CARD_PRICE;
    public static final ForgeConfigSpec.DoubleValue MAX_WITHDRAW;
    public static final ForgeConfigSpec.BooleanValue ATM_BILLS_ONLY;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Réglages de la banque").push("banque");
        STARTING_BALANCE = builder
                .comment("Solde (en euros) crédité à l'ouverture du compte d'un nouveau joueur.")
                .defineInRange("soldeDeDepart", 500.0, 0.0, 1_000_000_000.0);
        CARD_PRICE = builder
                .comment("Prix (en euros) d'une carte bancaire obtenue au distributeur (première carte ou remplacement).")
                .defineInRange("prixCarte", 10.0, 0.0, 1_000_000.0);
        builder.pop();

        builder.comment("Réglages des distributeurs automatiques").push("distributeur");
        MAX_WITHDRAW = builder
                .comment("Montant maximum (en euros) par retrait.")
                .defineInRange("retraitMaximum", 1000.0, 5.0, 1_000_000_000.0);
        ATM_BILLS_ONLY = builder
                .comment("Si vrai, comme un vrai DAB, les retraits se font uniquement en billets (multiples de 5 €).")
                .define("billetsUniquement", true);
        builder.pop();

        SPEC = builder.build();
    }

    private EconomyConfig() {}
}
