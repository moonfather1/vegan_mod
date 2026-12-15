package moonfather.vegan_mod.blocks;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Map;

public class DryingRackBlockEntityRenderer implements BlockEntityRenderer<DryingRackBlockEntity, DryingRackBlockEntityRenderer.SimpleRenderState>
{
    public DryingRackBlockEntityRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemModelResolver = context.itemModelResolver();
    }
    private final ItemModelResolver itemModelResolver;

    public static class Constructor implements BlockEntityRendererProvider<DryingRackBlockEntity, DryingRackBlockEntityRenderer.SimpleRenderState>
    {
        @Override
        public BlockEntityRenderer<DryingRackBlockEntity, SimpleRenderState> create(Context context)
        {
            return new DryingRackBlockEntityRenderer(context);
        }
    }

    //--------------------------------------------//

    @Override
    public SimpleRenderState createRenderState()
    {
        return new SimpleRenderState();
    }

    @Override
    public void extractRenderState(DryingRackBlockEntity blockEntity, SimpleRenderState renderState, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress)
    {
        BlockEntityRenderer.super.extractRenderState(blockEntity, renderState, partialTicks, cameraPosition, breakProgress);
        // and now fill in our stuff
        int seedBase = Long.valueOf(blockEntity.getBlockPos().asLong()).hashCode();
        renderState.direction = Direction.fromYRot((blockEntity.hashCode() % 4) * 90);
        if (! blockEntity.getItem().isEmpty())
        {
            ItemStackRenderState itemState = new ItemStackRenderState();
            itemModelResolver.updateForTopItem(itemState, blockEntity.getItem(), ItemDisplayContext.FIXED, blockEntity.getLevel(), null, seedBase + 1);
            renderState.item = itemState;
            renderState.is3d = is3d(blockEntity.getItem(), null, renderState.lightCoords);
        }
        else
        {
            renderState.item = null;
        }
    }

    @Override
    public void submit(SimpleRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState cameraRenderState)
    {
        ItemStackRenderState itemStack = state.item;
        if (itemStack != null)
        {
            poseStack.pushPose();
            poseStack.translate(0, 10.1/16f, 0);   // on top
            poseStack.translate(0.5D, 0, 0.5D); // center
            poseStack.mulPose(XPlus90); // lay items horizontal
            poseStack.mulPose(ZPlus180); // lay items horizontal
            float itemScale = 0.60f;
            poseStack.scale(itemScale, itemScale, itemScale / 1.03f); // last part flattens them a little. i don't know how else to deal with blocks
            if (state.is3d)
            {
                if (state.item.usesBlockLight())
                {
                    poseStack.translate(0, 0, +3.50/16d); // cubes are centered. lift them up a lot.
                }
                else
                {
                    // kelp like block items. nothing here
                }
            }
            poseStack.translate(0, 0, -0.25/16d); // nudge everything up a little.
            itemStack.submit(poseStack, nodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        }
    }



    private static final Matrix4fc XPlus90 = aroundX(90);   // new Quaternionf().fromAxisAngleDeg(1, 0, 0, 90);
    private static final Matrix4fc ZPlus180 = aroundZ(180); // new Quaternionf().fromAxisAngleDeg(0, 0, 1, 180);

    private static Matrix4fc aroundX(double angleInRad)
    {
        float c = (float) Math.cos(angleInRad), s = (float) Math.sin(angleInRad);
        return new Matrix4f(
                1f, 0, 0, 0,
                0, c, -s, 0,
                0, s, c, 0,
                0, 0, 0, 1
        );
    }
    private static Matrix4fc aroundX(int angleInDeg)
    {
        return aroundX(Math.toRadians(angleInDeg));
    }
    private static Matrix4fc aroundZ(double angleInRad)
    {
        float c = (float) Math.cos(angleInRad), s = (float) Math.sin(angleInRad);
        return new Matrix4f(
                c, -s, 0, 0,
                s, c, 0, 0,
                0, 0, 1, 0,
                0, 0, 0, 1
        );
    }


    private static Matrix4fc aroundZ(int angleInDeg)
    {
        return aroundZ(Math.toRadians(angleInDeg));
    }
    ///////////////////////////////////////////

    private static final Map<Item, Boolean> mapFor3d = new HashMap<>();

    private static boolean is3d(ItemStack itemStack, Level level, int packedLight)
    {
        Boolean cached = mapFor3d.getOrDefault(itemStack.getItem(), null);
        if (cached != null)
        {
            return cached;
        }
        boolean result = itemStack.getItem() instanceof BlockItem ;// && Minecraft.getInstance().getItemRenderer().getModel(itemStack, level, null, packedLight).isGui3d();
        mapFor3d.put(itemStack.getItem(), result);  // todo fix above
        return result;
    }

    public static class SimpleRenderState extends BlockEntityRenderState
    {
        public ItemStackRenderState item = new ItemStackRenderState();
        public Direction direction = Direction.EAST;
        public boolean is3d = false;
    }
}
