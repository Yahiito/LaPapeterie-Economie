package fr.lapapeterie.economie.client;

import fr.lapapeterie.economie.network.AtmStatePacket;
import net.minecraft.client.Minecraft;

/** Traitement des paquets côté client (classe chargée uniquement sur le client). */
public final class ClientPacketHandler {
    private ClientPacketHandler() {}

    public static void handleAtm(AtmStatePacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof AtmScreen screen && screen.getPos().equals(packet.pos)) {
            screen.update(packet);
        } else {
            minecraft.setScreen(new AtmScreen(packet));
        }
    }
}
