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

    public static final RegistryObject<Block> BORNE_DAB = BLOCKS.register("borne_dab",
            () -> new fr.lapapeterie.economie.block.AtmKioskBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(5.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> 4)));

    public static final RegistryObject<Block> CAISSE = shop("caisse", fr.lapapeterie.economie.shop.ShopKind.CAISSE, 3);
    public static final RegistryObject<Block> CAISSE_TPE = shop("caisse_tpe", fr.lapapeterie.economie.shop.ShopKind.CAISSE_TPE, 3);
    public static final RegistryObject<Block> CAISSE_AUTO = BLOCKS.register("caisse_auto", () -> new fr.lapapeterie.economie.block.KioskBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.METAL).strength(2.5F, 1200.0F).sound(SoundType.METAL).noOcclusion().lightLevel(state -> 5)));
    public static final RegistryObject<Block> TPE = shop("tpe", fr.lapapeterie.economie.shop.ShopKind.TPE, 2);
    public static final RegistryObject<Block> MONNAYEUR = shop("monnayeur", fr.lapapeterie.economie.shop.ShopKind.MONNAYEUR, 3);
    public static final RegistryObject<Block> PORTIQUE = shop("portique_antivol", fr.lapapeterie.economie.shop.ShopKind.PORTIQUE, 3);

    public static final RegistryObject<Block> ETAGERE = shelf("etagere", fr.lapapeterie.economie.shop.ShelfStyle.ETAGERE, SoundType.WOOD);
    public static final RegistryObject<Block> GONDOLE = shelf("gondole", fr.lapapeterie.economie.shop.ShelfStyle.GONDOLE, SoundType.METAL);
    public static final RegistryObject<Block> RAYONNAGE_MURAL = shelf("rayonnage_mural", fr.lapapeterie.economie.shop.ShelfStyle.MURALE, SoundType.METAL);
    public static final RegistryObject<Block> PORTANT = shelf("portant", fr.lapapeterie.economie.shop.ShelfStyle.DRESSING, SoundType.METAL);
    public static final RegistryObject<Block> ETAL = shelf("etal", fr.lapapeterie.economie.shop.ShelfStyle.ETAL, SoundType.WOOD);
    public static final RegistryObject<Block> FRIGO = BLOCKS.register("frigo", () -> new fr.lapapeterie.economie.block.FridgeBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(2.5F, 600.0F).sound(SoundType.METAL).noOcclusion().lightLevel(s -> 6)));

    private static RegistryObject<Block> shelf(String id, fr.lapapeterie.economie.shop.ShelfStyle style, SoundType sound) {
        return BLOCKS.register(id, () -> new fr.lapapeterie.economie.block.ShelfBlock(style,
                BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0F, 600.0F).sound(sound).noOcclusion()));
    }

    private static RegistryObject<Block> shop(String id, fr.lapapeterie.economie.shop.ShopKind kind, int light) {
        return BLOCKS.register(id, () -> new fr.lapapeterie.economie.block.ShopBlock(kind, BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL).strength(2.5F, 1200.0F).sound(SoundType.METAL).noOcclusion()
                .lightLevel(state -> light)));
    }

    private ModBlocks() {}
}
