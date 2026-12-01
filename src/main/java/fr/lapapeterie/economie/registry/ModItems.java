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

    public static Item money(Denomination denomination) {
        return MONEY.get(denomination).get();
    }

    private ModItems() {}
}
