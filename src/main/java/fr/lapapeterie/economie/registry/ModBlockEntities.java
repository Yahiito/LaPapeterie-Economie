package fr.lapapeterie.economie.registry;

import fr.lapapeterie.economie.LaPapeterieEconomie;
import fr.lapapeterie.economie.shop.ShopBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, LaPapeterieEconomie.MODID);

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<ShopBlockEntity>> SHOP = BLOCK_ENTITIES.register("magasin",
            () -> BlockEntityType.Builder.of(ShopBlockEntity::new, ModBlocks.CAISSE.get(), ModBlocks.TPE.get(),
                    ModBlocks.MONNAYEUR.get(), ModBlocks.PORTIQUE.get()).build(null));

    private ModBlockEntities() {}
}
