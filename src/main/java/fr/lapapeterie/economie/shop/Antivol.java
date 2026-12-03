package fr.lapapeterie.economie.shop;

import fr.lapapeterie.economie.item.BankCardItem;
import fr.lapapeterie.economie.item.CurrencyItem;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Étiquette antivol posée sur un article : magasin (position de la caisse) et prix unitaire.
 * Retirée au paiement ; un article encore étiqueté fait sonner le portique.
 */
public final class Antivol {
    public static final String TAG = "lp_antivol";

    public record Tag(BlockPos shop, long unitPrice, String shopName) {}

    private Antivol() {}

    public static boolean canTag(ItemStack stack) {
        return !stack.isEmpty() && !(stack.getItem() instanceof CurrencyItem) && !(stack.getItem() instanceof BankCardItem)
                && !(stack.getItem() instanceof fr.lapapeterie.economie.item.EtiqueteuseItem);
    }

    @Nullable
    public static Tag get(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root == null || !root.contains(TAG)) {
            return null;
        }
        CompoundTag t = root.getCompound(TAG);
        return new Tag(BlockPos.of(t.getLong("shop")), t.getLong("price"), t.getString("name"));
    }

    public static void set(ItemStack stack, BlockPos shop, long unitPrice, String shopName) {
        CompoundTag t = new CompoundTag();
        t.putLong("shop", shop.asLong());
        t.putLong("price", unitPrice);
        t.putString("name", shopName);
        stack.getOrCreateTag().put(TAG, t);
    }

    public static void remove(ItemStack stack) {
        CompoundTag root = stack.getTag();
        if (root != null) {
            root.remove(TAG);
            if (root.isEmpty()) {
                stack.setTag(null);
            }
        }
    }

    public static boolean hasAny(Player player) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (get(inv.getItem(i)) != null) {
                return true;
            }
        }
        return false;
    }

    /** Articles étiquetés pour ce magasin, une ligne par pile. */
    public static List<ShopBlockEntity.Line> scan(Player player, BlockPos shop) {
        List<ShopBlockEntity.Line> lines = new ArrayList<>();
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            Tag tag = get(stack);
            if (tag != null && tag.shop().equals(shop)) {
                String label = (stack.getCount() > 1 ? stack.getCount() + "× " : "") + stripTag(stack);
                lines.add(new ShopBlockEntity.Line(label, tag.unitPrice() * stack.getCount(), true));
            }
        }
        return lines;
    }

    private static String stripTag(ItemStack stack) {
        return stack.getHoverName().getString();
    }

    public static void removeAll(Player player, BlockPos shop) {
        Inventory inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            Tag tag = get(stack);
            if (tag != null && tag.shop().equals(shop)) {
                remove(stack);
            }
        }
    }
}
