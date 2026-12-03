package fr.lapapeterie.economie.network;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Serveur → client : ouvre ou met à jour l'écran de caisse (« caisse ») ou de TPE (« tpe »). */
public class ShopStatePacket {
    public final BlockPos pos;
    public final String screen;
    public final CompoundTag data;

    public ShopStatePacket(BlockPos pos, String screen, CompoundTag data) {
        this.pos = pos;
        this.screen = screen;
        this.data = data;
    }

    public ShopStatePacket(FriendlyByteBuf buf) {
        this(buf.readBlockPos(), buf.readUtf(16), buf.readNbt());
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeUtf(screen, 16);
        buf.writeNbt(data);
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> fr.lapapeterie.economie.client.ClientPacketHandler.handleShop(this));
    }
}
