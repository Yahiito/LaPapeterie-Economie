package fr.lapapeterie.economie.bank;

import fr.lapapeterie.economie.LaPapeterieEconomie;
import fr.lapapeterie.economie.config.EconomyConfig;
import fr.lapapeterie.economie.item.BankCardItem;
import fr.lapapeterie.economie.money.CashHelper;
import fr.lapapeterie.economie.money.MoneyFormat;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * API publique de « La Papeterie - Économie ».
 * <p>
 * Tous les montants sont en <b>centimes</b> (1 € = 100). Les méthodes doivent être
 * appelées côté serveur, sur le thread principal.
 */
public final class EconomyAPI {
    private static final SecureRandom RANDOM = new SecureRandom();

    private EconomyAPI() {}

    /** Résultat d'un paiement. */
    public enum PaymentResult {
        OK,
        NO_CARD,
        INSUFFICIENT_FUNDS
    }

    private static BankData data() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            throw new IllegalStateException("L'API économie ne peut être utilisée que lorsqu'un serveur tourne.");
        }
        return BankData.get(server);
    }

    // ------------------------------------------------------------------ Comptes

    public static boolean hasAccount(UUID player) {
        return data().get(player) != null;
    }

    /** Renvoie le compte du joueur, en l'ouvrant (avec le solde de départ) s'il n'existe pas. */
    public static BankData.Account ensureAccount(UUID player, String name) {
        BankData data = data();
        BankData.Account account = data.get(player);
        if (account == null) {
            account = data.create(player, name, MoneyFormat.toCents(EconomyConfig.STARTING_BALANCE.get()));
            LaPapeterieEconomie.LOGGER.info("[Banque] Compte ouvert pour {} ({})", name, player);
        } else if (name != null && !name.isEmpty() && !name.equals(account.name)) {
            account.name = name;
            data.setDirty();
        }
        return account;
    }

    /** Pseudo connu pour ce compte (ou l'UUID si inconnu). */
    public static String getName(UUID player) {
        BankData.Account account = data().get(player);
        return account != null && account.name != null && !account.name.isEmpty() ? account.name : player.toString();
    }

    public static long getBalance(UUID player) {
        BankData.Account account = data().get(player);
        return account == null ? 0 : account.balance;
    }

    public static List<BankData.Transaction> getHistory(UUID player) {
        BankData.Account account = data().get(player);
        return account == null ? List.of() : account.getHistory();
    }

    /** Les comptes les plus riches, du plus riche au moins riche. */
    public static List<Map.Entry<UUID, BankData.Account>> getRichest(int limit) {
        List<Map.Entry<UUID, BankData.Account>> entries = new ArrayList<>(data().all().entrySet());
        entries.sort(Comparator.comparingLong((Map.Entry<UUID, BankData.Account> e) -> e.getValue().balance).reversed());
        return entries.subList(0, Math.min(limit, entries.size()));
    }

    // -------------------------------------------------------------- Opérations

    /** Crédite le compte. */
    public static void deposit(UUID player, long cents, String label) {
        if (cents <= 0) {
            return;
        }
        BankData data = data();
        BankData.Account account = ensureAccount(player, null);
        account.balance += cents;
        account.record(cents, label);
        data.setDirty();
    }

    /**
     * Débite le compte si le solde est suffisant.
     * @return false si le solde est insuffisant (rien n'est débité).
     */
    public static boolean withdraw(UUID player, long cents, String label) {
        if (cents < 0) {
            return false;
        }
        BankData data = data();
        BankData.Account account = ensureAccount(player, null);
        if (account.balance < cents) {
            return false;
        }
        if (cents > 0) {
            account.balance -= cents;
            account.record(-cents, label);
            data.setDirty();
        }
        return true;
    }

    /** Débite le compte même si le solde devient négatif (amendes, taxes...). */
    public static void forceWithdraw(UUID player, long cents, String label) {
        if (cents <= 0) {
            return;
        }
        BankData data = data();
        BankData.Account account = ensureAccount(player, null);
        account.balance -= cents;
        account.record(-cents, label);
        data.setDirty();
    }

    /** Fixe le solde (administration). */
    public static void setBalance(UUID player, long cents, String label) {
        BankData data = data();
        BankData.Account account = ensureAccount(player, null);
        long delta = cents - account.balance;
        account.balance = cents;
        account.record(delta, label);
        data.setDirty();
    }

    /** Virement de compte à compte. */
    public static boolean transfer(UUID from, UUID to, long cents, String label) {
        if (cents <= 0 || from.equals(to)) {
            return false;
        }
        if (!withdraw(from, cents, label + " → " + getName(to))) {
            return false;
        }
        deposit(to, cents, label + " ← " + getName(from));
        return true;
    }

    // ------------------------------------------------------------------ Cartes

    /** Génère un numéro de carte au format « 4973 1234 5678 9012 ». */
    public static String newCardNumber() {
        StringBuilder sb = new StringBuilder("4973");
        for (int i = 0; i < 12; i++) {
            if (i % 4 == 0) {
                sb.append(' ');
            }
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * Émet une nouvelle carte pour le joueur. L'ancienne carte (s'il y en avait une)
     * est mise en opposition et ne fonctionnera plus.
     */
    public static ItemStack issueCard(ServerPlayer player) {
        BankData data = data();
        BankData.Account account = ensureAccount(player.getUUID(), player.getGameProfile().getName());
        account.cardNumber = newCardNumber();
        data.setDirty();
        return BankCardItem.create(player.getUUID(), player.getGameProfile().getName(), account.cardNumber);
    }

    /** Vrai si la carte appartient au joueur et n'est pas en opposition. */
    public static boolean isCardValid(ItemStack stack, UUID player) {
        if (!(stack.getItem() instanceof BankCardItem)) {
            return false;
        }
        UUID owner = BankCardItem.getOwner(stack);
        String number = BankCardItem.getNumber(stack);
        if (owner == null || !owner.equals(player) || number == null) {
            return false;
        }
        BankData.Account account = data().get(player);
        return account != null && number.equals(account.cardNumber);
    }

    /** Cherche dans l'inventaire une carte valide appartenant au joueur. */
    public static ItemStack findValidCard(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (isCardValid(stack, player.getUUID())) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public static boolean hasValidCard(ServerPlayer player) {
        return !findValidCard(player).isEmpty();
    }

    // -------------------------------------------------------------- Paiements

    /** Paiement par carte bancaire (le joueur doit avoir sa carte sur lui). */
    public static PaymentResult payByCard(ServerPlayer player, long cents, String label) {
        if (!hasValidCard(player)) {
            return PaymentResult.NO_CARD;
        }
        return withdraw(player.getUUID(), cents, label) ? PaymentResult.OK : PaymentResult.INSUFFICIENT_FUNDS;
    }

    /** Paiement en liquide, la monnaie est rendue automatiquement. */
    public static PaymentResult payInCash(ServerPlayer player, long cents) {
        return CashHelper.takeCash(player, cents) ? PaymentResult.OK : PaymentResult.INSUFFICIENT_FUNDS;
    }

    public static String format(long cents) {
        return MoneyFormat.format(cents);
    }
}
