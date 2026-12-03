package fr.lapapeterie.economie.network;

import fr.lapapeterie.economie.LaPapeterieEconomie;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {
    private static final String VERSION = "2";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(LaPapeterieEconomie.MODID, "main"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private ModNetwork() {}

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(AtmStatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(AtmStatePacket::encode)
                .decoder(AtmStatePacket::new)
                .consumerMainThread(AtmStatePacket::handle)
                .add();
        CHANNEL.messageBuilder(AtmActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AtmActionPacket::encode)
                .decoder(AtmActionPacket::new)
                .consumerMainThread(AtmActionPacket::handle)
                .add();
        CHANNEL.messageBuilder(ShopStatePacket.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ShopStatePacket::encode).decoder(ShopStatePacket::new)
                .consumerMainThread(ShopStatePacket::handle).add();
        CHANNEL.messageBuilder(ShopActionPacket.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ShopActionPacket::encode).decoder(ShopActionPacket::new)
                .consumerMainThread(ShopActionPacket::handle).add();
    }

    public static void sendTo(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}
