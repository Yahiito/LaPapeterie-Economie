package fr.lapapeterie.economie.client;

import fr.lapapeterie.economie.LaPapeterieEconomie;
import fr.lapapeterie.economie.client.render.ShopRenderer;
import fr.lapapeterie.economie.money.MoneyFormat;
import fr.lapapeterie.economie.registry.ModBlockEntities;
import fr.lapapeterie.economie.shop.Antivol;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Initialisation côté client : écrans des magasins et infobulle antivol. */
public final class ClientEvents {
    private ClientEvents() {}

    @Mod.EventBusSubscriber(modid = LaPapeterieEconomie.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        private ModEvents() {}

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.SHOP.get(), ShopRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.SHELF.get(), fr.lapapeterie.economie.client.render.ShelfRenderer::new);
            event.registerBlockEntityRenderer(ModBlockEntities.FRIDGE.get(), fr.lapapeterie.economie.client.render.FridgeRenderer::new);
        }
    }

    @Mod.EventBusSubscriber(modid = LaPapeterieEconomie.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeEvents {
        private ForgeEvents() {}

        @SubscribeEvent
        public static void onTooltip(ItemTooltipEvent event) {
            Antivol.Tag tag = Antivol.get(event.getItemStack());
            if (tag != null) {
                event.getToolTip().add(Component.literal("🔒 Antivol — " + MoneyFormat.format(tag.unitPrice()) + " l'unité")
                        .withStyle(ChatFormatting.RED));
                event.getToolTip().add(Component.literal("Non payé · " + tag.shopName()).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }
}
