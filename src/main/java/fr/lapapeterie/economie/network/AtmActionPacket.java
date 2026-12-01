package fr.lapapeterie.economie.network;

import fr.lapapeterie.economie.bank.AtmService;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client → serveur : action demandée au distributeur. */
public class AtmActionPacket {
    public enum Action {
        WITHDRAW,
        DEPOSIT_ALL,
        GET_CARD
    }

    public final BlockPos pos;
    public final Action action;
    public final long cents;

    public AtmActionPacket(BlockPos pos, Action action, long cents) {
        this.pos = pos;
        this.action = action;
        this.cents = cents;
    }

    public AtmActionPacket(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
        this.action = buf.readEnum(Action.class);
        this.cents = buf.readLong();
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeEnum(action);
        buf.writeLong(cents);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player != null) {
            AtmService.handle(player, this);
        }
    }
}
