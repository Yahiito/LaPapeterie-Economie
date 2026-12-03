package fr.lapapeterie.economie.shop;

import fr.lapapeterie.economie.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Frigo vitré de magasin (27 places). Un article rangé reçoit l'étiquette antivol au prix connu
 * par la caisse ; le client se sert et paie en caisse.
 */
public class FridgeBlockEntity extends BaseContainerBlockEntity {
    private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
    @Nullable private BlockPos link;
    private int viewers;

    public FridgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FRIDGE.get(), pos, state);
    }

    @Nullable public BlockPos getLink() { return link; }

    public boolean isOpen() {
        return viewers > 0;
    }

    @Nullable
    public ShopBlockEntity caisse() {
        if (level == null) {
            return null;
        }
        ShopBlockEntity caisse = ShopService.caisseAt(level, link);
        if (caisse == null && !level.isClientSide) {
            caisse = ShopService.nearestCaisse(level, worldPosition);
            link = caisse == null ? null : caisse.getBlockPos().immutable();
            sync();
        }
        return caisse;
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.literal("Frigo");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return ChestMenu.threeRows(id, inventory, this);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack out = ContainerHelper.removeItem(items, slot, amount);
        sync();
        return out;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (level != null && !level.isClientSide && Antivol.canTag(stack) && Antivol.get(stack) == null) {
            ShopBlockEntity caisse = caisse();
            if (caisse != null) {
                long price = caisse.catalogPrice(stack);
                if (price > 0) {
                    Antivol.set(stack, caisse.getBlockPos(), price, ShopService.displayName(caisse));
                }
            }
        }
        items.set(slot, stack);
        sync();
    }

    @Override
    public boolean stillValid(Player player) {
        return player.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }

    @Override
    public void startOpen(Player player) {
        viewers++;
        sync();
    }

    @Override
    public void stopOpen(Player player) {
        viewers = Math.max(0, viewers - 1);
        sync();
    }

    @Override
    public void clearContent() {
        items.clear();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        if (link != null) {
            tag.put("link", NbtUtils.writeBlockPos(link));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items = NonNullList.withSize(27, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items);
        link = tag.contains("link") ? NbtUtils.readBlockPos(tag.getCompound("link")) : null;
        viewers = tag.getInt("viewers");
    }

    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(worldPosition, worldPosition.offset(1, 2, 1));
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        // Les 12 premiers articles, visibles derrière la vitre
        NonNullList<ItemStack> shown = NonNullList.withSize(27, ItemStack.EMPTY);
        int n = 0;
        for (int i = 0; i < items.size() && n < 12; i++) {
            if (!items.get(i).isEmpty()) {
                shown.set(n++, items.get(i).copyWithCount(1));
            }
        }
        ContainerHelper.saveAllItems(tag, shown);
        tag.putInt("viewers", viewers);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
