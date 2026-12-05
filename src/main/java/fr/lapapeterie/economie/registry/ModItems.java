package fr.lapapeterie.economie.registry;

import fr.lapapeterie.economie.LaPapeterieEconomie;
import fr.lapapeterie.economie.item.BankCardItem;
import fr.lapapeterie.economie.item.CurrencyItem;
import fr.lapapeterie.economie.money.Denomination;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, LaPapeterieEconomie.MODID);

    private static final Map<Denomination, RegistryObject<Item>> MONEY = new EnumMap<>(Denomination.class);

    static {
        for (Denomination denomination : Denomination.values()) {
            MONEY.put(denomination, ITEMS.register(denomination.id(), () -> new CurrencyItem(denomination)));
        }
    }

    public static final RegistryObject<Item> CARTE_BANCAIRE = ITEMS.register("carte_bancaire",
            () -> new BankCardItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> DISTRIBUTEUR = ITEMS.register("distributeur",
            () -> new BlockItem(ModBlocks.DISTRIBUTEUR.get(), new Item.Properties()));
    public static final RegistryObject<Item> BORNE_DAB = ITEMS.register("borne_dab",
            () -> new BlockItem(ModBlocks.BORNE_DAB.get(), new Item.Properties()));

    public static final RegistryObject<Item> CAISSE = ITEMS.register("caisse", () -> new BlockItem(ModBlocks.CAISSE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CAISSE_TPE = ITEMS.register("caisse_tpe", () -> new BlockItem(ModBlocks.CAISSE_TPE.get(), new Item.Properties()));
    public static final RegistryObject<Item> CAISSE_AUTO = ITEMS.register("caisse_auto", () -> new BlockItem(ModBlocks.CAISSE_AUTO.get(), new Item.Properties()));
    public static final RegistryObject<Item> TPE = ITEMS.register("tpe", () -> new BlockItem(ModBlocks.TPE.get(), new Item.Properties()));
    public static final RegistryObject<Item> MONNAYEUR = ITEMS.register("monnayeur", () -> new BlockItem(ModBlocks.MONNAYEUR.get(), new Item.Properties()));
    public static final RegistryObject<Item> PORTIQUE = ITEMS.register("portique_antivol", () -> new BlockItem(ModBlocks.PORTIQUE.get(), new Item.Properties()));
    public static final RegistryObject<Item> ETAGERE = ITEMS.register("etagere", () -> new BlockItem(ModBlocks.ETAGERE.get(), new Item.Properties()));
    public static final RegistryObject<Item> GONDOLE = ITEMS.register("gondole", () -> new BlockItem(ModBlocks.GONDOLE.get(), new Item.Properties()));
    public static final RegistryObject<Item> RAYONNAGE_MURAL = ITEMS.register("rayonnage_mural", () -> new BlockItem(ModBlocks.RAYONNAGE_MURAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> PORTANT = ITEMS.register("portant", () -> new BlockItem(ModBlocks.PORTANT.get(), new Item.Properties()));
    public static final RegistryObject<Item> ETAL = ITEMS.register("etal", () -> new BlockItem(ModBlocks.ETAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> FRIGO = ITEMS.register("frigo", () -> new BlockItem(ModBlocks.FRIGO.get(), new Item.Properties()));
    public static final RegistryObject<Item> ETIQUETEUSE = ITEMS.register("etiqueteuse",
            () -> new fr.lapapeterie.economie.item.EtiqueteuseItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CLE_GERANT = ITEMS.register("cle_gerant",
            () -> new fr.lapapeterie.economie.item.CleGerantItem(new Item.Properties().stacksTo(1)));

    public static Item money(Denomination denomination) {
        return MONEY.get(denomination).get();
    }

    private ModItems() {}
}
