package fr.lapapeterie.economie.registry;

import fr.lapapeterie.economie.LaPapeterieEconomie;
import fr.lapapeterie.economie.block.AtmBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, LaPapeterieEconomie.MODID);

    public static final RegistryObject<Block> DISTRIBUTEUR = BLOCKS.register("distributeur",
            () -> new AtmBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 4)));

    private ModBlocks() {}
}
