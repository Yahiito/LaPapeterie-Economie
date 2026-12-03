package fr.lapapeterie.economie;

import com.mojang.logging.LogUtils;
import fr.lapapeterie.economie.config.EconomyConfig;
import fr.lapapeterie.economie.network.ModNetwork;
import fr.lapapeterie.economie.registry.ModBlocks;
import fr.lapapeterie.economie.registry.ModCreativeTabs;
import fr.lapapeterie.economie.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * La Papeterie - Économie : euros (pièces et billets), comptes bancaires,
 * cartes bancaires, distributeurs automatiques et commandes d'administration.
 */
@Mod(LaPapeterieEconomie.MODID)
public class LaPapeterieEconomie {
    public static final String MODID = "lapapeterie_economie";
    public static final Logger LOGGER = LogUtils.getLogger();

    public LaPapeterieEconomie() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        fr.lapapeterie.economie.registry.ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        modBus.addListener(this::commonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, EconomyConfig.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
