package fr.lapapeterie.economie.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.lapapeterie.economie.block.FridgeBlock;
import fr.lapapeterie.economie.shop.FridgeBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Articles visibles derrière la vitre du frigo (3 clayettes) et éclairage intérieur. */
public class FridgeRenderer implements BlockEntityRenderer<FridgeBlockEntity> {
    private final ItemRenderer items;

    public FridgeRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(FridgeBlockEntity fridge, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        RenderUtil.faceFront(pose, fridge.getBlockState().getValue(FridgeBlock.FACING));
        float[] shelves = {1.5F / 16, 9F / 16, 16.5F / 16, 24F / 16};
        for (int i = 0; i < 12; i++) {
            ItemStack stack = fridge.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            pose.pushPose();
            pose.translate(-0.25F + (i % 3) * 0.25F, shelves[i / 3] + 0.09F, 0.0F);
            pose.scale(0.24F, 0.24F, 0.24F);
            items.renderStatic(stack, ItemDisplayContext.FIXED, RenderUtil.FULL_BRIGHT, overlay, pose, buffers, fridge.getLevel(), (int) fridge.getBlockPos().asLong() + i);
            pose.popPose();
        }
        pose.popPose();
    }
}
