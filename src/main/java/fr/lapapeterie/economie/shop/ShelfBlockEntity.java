package fr.lapapeterie.economie.shop;

import fr.lapapeterie.economie.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Étagère de magasin : 6 cases (3 colonnes × 2 niveaux), chacune avec un article, un stock et un prix.
 * Un article pris par un client reçoit l'étiquette antivol au prix de la case.
 */
public class ShelfBlockEntity extends BlockEntity {
    public static final int SLOTS = 9;
    public static final int MAX_STOCK = 512;

    private final ItemStack[] items = new ItemStack[SLOTS];
    private final int[] counts = new int[SLOTS];
    private final long[] prices = new long[SLOTS];
    @Nullable private BlockPos link;

    public ShelfBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SHELF.get(), pos, state);
        java.util.Arrays.fill(items, ItemStack.EMPTY);
    }

    public ShelfStyle style() {
        return getBlockState().getBlock() instanceof fr.lapapeterie.economie.block.ShelfBlock b ? b.style() : ShelfStyle.ETAGERE;
    }

    public ItemStack item(int slot) { return items[slot]; }
    public int count(int slot) { return counts[slot]; }
    public long price(int slot) { return prices[slot]; }
    @Nullable public BlockPos getLink() { return link; }

    public void setLink(@Nullable BlockPos link) {
        this.link = link;
        changed();
    }

    public void setPrice(int slot, long cents) {
        prices[slot] = Math.max(0, cents);
        changed();
    }

    /** Ajoute des articles (même objet que la case, ou case vide). Renvoie le nombre ajouté. */
    public int add(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        ItemStack template = stack.copyWithCount(1);
        Antivol.remove(template);
        if (counts[slot] > 0 && !ItemStack.isSameItemSameTags(items[slot], template)) {
            return 0;
        }
        int added = Math.min(stack.getCount(), MAX_STOCK - counts[slot]);
        if (added <= 0) {
            return 0;
        }
        items[slot] = template;
        counts[slot] += added;
        changed();
        return added;
    }

    /** Retire des articles. Renvoie la pile retirée (sans étiquette). */
    public ItemStack take(int slot, int amount) {
        int n = Math.min(amount, Math.min(counts[slot], items[slot].getMaxStackSize()));
        if (n <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack out = items[slot].copyWithCount(n);
        counts[slot] -= n;
        if (counts[slot] == 0) {
            items[slot] = ItemStack.EMPTY;
        }
        changed();
        return out;
    }

    public void changed() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        write(tag);
    }

    private void write(CompoundTag tag) {
        ListTag list = new ListTag();
        for (int i = 0; i < SLOTS; i++) {
            CompoundTag s = new CompoundTag();
            if (!items[i].isEmpty()) {
                s.put("item", items[i].save(new CompoundTag()));
            }
            s.putInt("count", counts[i]);
            s.putLong("price", prices[i]);
            list.add(s);
        }
        tag.put("slots", list);
        if (link != null) {
            tag.put("link", NbtUtils.writeBlockPos(link));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ListTag list = tag.getList("slots", Tag.TAG_COMPOUND);
        for (int i = 0; i < SLOTS; i++) {
            CompoundTag s = i < list.size() ? list.getCompound(i) : new CompoundTag();
            items[i] = s.contains("item") ? ItemStack.of(s.getCompound("item")) : ItemStack.EMPTY;
            counts[i] = items[i].isEmpty() ? 0 : s.getInt("count");
            prices[i] = s.getLong("price");
        }
        link = tag.contains("link") ? NbtUtils.readBlockPos(tag.getCompound("link")) : null;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        write(tag);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
