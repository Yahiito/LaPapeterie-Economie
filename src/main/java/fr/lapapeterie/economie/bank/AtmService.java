package fr.lapapeterie.economie.bank;

import fr.lapapeterie.economie.LaPapeterieEconomie;
import fr.lapapeterie.economie.block.AtmBlock;
import fr.lapapeterie.economie.config.EconomyConfig;
import fr.lapapeterie.economie.item.BankCardItem;
import fr.lapapeterie.economie.money.CashHelper;
import fr.lapapeterie.economie.money.MoneyFormat;
import fr.lapapeterie.economie.network.AtmActionPacket;
import fr.lapapeterie.economie.network.AtmStatePacket;
import fr.lapapeterie.economie.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/** Logique serveur des distributeurs automatiques. */
public final class AtmService {
    private static final double MAX_DISTANCE_SQ = 8 * 8;
    private static final int HISTORY_LINES = 6;

    private AtmService() {}

    public static void open(ServerPlayer player, BlockPos pos) {
        EconomyAPI.ensureAccount(player.getUUID(), player.getGameProfile().getName());
        sendState(player, pos, "", false);
    }

    public static void handle(ServerPlayer player, AtmActionPacket packet) {
        BlockPos pos = packet.pos;
        if (player.distanceToSqr(Vec3.atCenterOf(pos)) > MAX_DISTANCE_SQ
                || !(player.level().getBlockState(pos).getBlock() instanceof AtmBlock)) {
            return;
        }
        String name = player.getGameProfile().getName();
        EconomyAPI.ensureAccount(player.getUUID(), name);

        switch (packet.action) {
            case GET_CARD -> {
                long price = MoneyFormat.toCents(EconomyConfig.CARD_PRICE.get());
                if (!EconomyAPI.withdraw(player.getUUID(), price, "Frais de carte bancaire")) {
                    sendState(player, pos, "Solde insuffisant pour commander une carte.", true);
                    return;
                }
                ItemStack card = EconomyAPI.issueCard(player);
                if (!player.getInventory().add(card)) {
                    player.drop(card, false);
                }
                LaPapeterieEconomie.LOGGER.info("[Banque] Nouvelle carte émise pour {}", name);
                sendState(player, pos, "Voici votre nouvelle carte. Les anciennes cartes sont en opposition.", false);
            }
            case WITHDRAW -> {
                if (!EconomyAPI.hasValidCard(player)) {
                    sendState(player, pos, "Carte absente ou refusée.", true);
                    return;
                }
                long cents = packet.cents;
                long max = MoneyFormat.toCents(EconomyConfig.MAX_WITHDRAW.get());
                boolean billsOnly = EconomyConfig.ATM_BILLS_ONLY.get();
                if (cents <= 0) {
                    sendState(player, pos, "Montant invalide.", true);
                    return;
                }
                if (billsOnly && cents % 500 != 0) {
                    sendState(player, pos, "Le distributeur ne délivre que des billets (multiples de 5 €).", true);
                    return;
                }
                if (cents > max) {
                    sendState(player, pos, "Plafond de retrait : " + MoneyFormat.format(max) + ".", true);
                    return;
                }
                if (!EconomyAPI.withdraw(player.getUUID(), cents, "Retrait DAB")) {
                    sendState(player, pos, "Solde insuffisant.", true);
                    return;
                }
                CashHelper.giveCash(player, cents, true);
                playSound(player, pos);
                sendState(player, pos, "Retrait de " + MoneyFormat.format(cents) + " effectué. N'oubliez pas vos billets !", false);
            }
            case DEPOSIT_ALL -> {
                if (!EconomyAPI.hasValidCard(player)) {
                    sendState(player, pos, "Carte absente ou refusée.", true);
                    return;
                }
                long cents = CashHelper.removeAllCash(player);
                if (cents <= 0) {
                    sendState(player, pos, "Vous n'avez pas d'argent liquide sur vous.", true);
                    return;
                }
                EconomyAPI.deposit(player.getUUID(), cents, "Dépôt DAB");
                playSound(player, pos);
                sendState(player, pos, "Dépôt de " + MoneyFormat.format(cents) + " effectué.", false);
            }
        }
    }

    private static void playSound(ServerPlayer player, BlockPos pos) {
        player.level().playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.BLOCKS, 0.8F, 1.2F);
    }

    public static void sendState(ServerPlayer player, BlockPos pos, String message, boolean error) {
        BankData.Account account = EconomyAPI.ensureAccount(player.getUUID(), player.getGameProfile().getName());
        ItemStack card = EconomyAPI.findValidCard(player);
        SimpleDateFormat format = new SimpleDateFormat("dd/MM HH:mm");
        List<String> history = new ArrayList<>();
        for (BankData.Transaction transaction : account.getHistory()) {
            if (history.size() >= HISTORY_LINES) {
                break;
            }
            String amount = (transaction.delta() > 0 ? "+" : "") + MoneyFormat.format(transaction.delta());
            history.add(format.format(new Date(transaction.time())) + "  " + amount + "  " + transaction.label());
        }
        ModNetwork.sendTo(player, new AtmStatePacket(
                pos,
                !card.isEmpty(),
                player.getGameProfile().getName(),
                card.isEmpty() ? "" : BankCardItem.mask(BankCardItem.getNumber(card)),
                account.getBalance(),
                CashHelper.countCash(player),
                MoneyFormat.toCents(EconomyConfig.CARD_PRICE.get()),
                EconomyConfig.ATM_BILLS_ONLY.get(),
                history,
                message,
                error));
    }
}
