package moonfather.vegan_mod.blocks;

import moonfather.vegan_mod.VeganMod;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KilnScreen extends AbstractContainerScreen<KilnMenu>
{
    public KilnScreen(KilnMenu menu, Inventory playerInventory, Component title) { super(menu, playerInventory, title); }

    public static class Constructor implements MenuScreens.ScreenConstructor<KilnMenu, KilnScreen>
    {
        @Override
        public KilnScreen create(KilnMenu menu, Inventory inventory, Component title)
        {
            return new KilnScreen(menu, inventory, title);
        }
    }

    ///////////////////////////////////////////////////////////////////



    @Override
    public void extractBackground(GuiGraphicsExtractor graphics)
    {
        super.extractBackground(graphics); // renders gray shading in the back, then calls renderBg
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        graphics.blit(GuiPipeline.TEXTURED, BG_LOCATION, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        if (this.getMenu().getProgressPosition() > 0)
        {
            int yLine = 14 - (Mth.ceil(13f /*fire is 14x14*/ * this.menu.getProgressPosition() / this.menu.getProgressTarget()) + 1);
            yLine = 14; // just give me the whole fire;
            graphics.blitSprite(GuiPipeline.TEXTURED, LIT_PROGRESS_SPRITE, 14, 14, 0, 14 - yLine, x + 56, y + 36 + 14 - yLine, 14, yLine);
            /// ////////////
            int xSize = Mth.ceil(24.0F * this.menu.getProgressPosition() / this.menu.getProgressTarget()); // arrow is 24
            graphics.blitSprite(GuiPipeline.TEXTURED, BURN_PROGRESS_SPRITE, 24, 16, 0, 0, x + 79, y + 34, xSize, 16);
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics)
    {
        super.extractRenderState(graphics);
        if (this.menu.getCarried().isEmpty() && this.getHoveredSlot() != null && ! this.getHoveredSlot().slot().hasItem() && this.getHoveredSlot().slot().index == KilnMenu.SLOT_BYPRODUCT)
        {
            if (this.minecraft.gui.screen() != null)
            {
                List<Component> list;
                if (this.getMenu().getOilAmount() < 250)
                {
                    list = tooltipByproduct0;
                    if (tooltipByproduct0.isEmpty())
                    {
                        initTooltip(tooltipByproduct0, "0");
                    }
                }
                else if (this.getMenu().getOilAmount() < 500)
                {
                    list = tooltipByproduct1;
                    if (tooltipByproduct1.isEmpty())
                    {
                        initTooltip(tooltipByproduct1, "1");
                    }
                }
                else
                {
                    list = tooltipByproduct2;
                    if (tooltipByproduct2.isEmpty())
                    {
                        initTooltip(tooltipByproduct2, "2");
                    }
                }
                graphics.setComponentTooltipForNextFrame(this.font, list, graphics.mouseX(), graphics.mouseY());
            }
        }
    }

    private static void initTooltip(List<Component> list, String suffix)
    {
        list.add(title);
        Arrays.stream(Language.getInstance().getOrDefault(BYPRODUCT_SLOT_TEXT_KEY + suffix)
                        .split("\n"))
                .forEach(text -> list.add(Component.literal(text).withStyle(ChatFormatting.DARK_GRAY)));
    }
    private static final String BYPRODUCT_SLOT_TEXT_KEY = "message.vegan_mod.kiln_byproduct_slot_";

    private static final List<Component> tooltipByproduct0 = new ArrayList<>(15), tooltipByproduct1 = new ArrayList<>(15), tooltipByproduct2 = new ArrayList<>(15);
    private static final Component title = Component.translatable(BYPRODUCT_SLOT_TEXT_KEY + "T").withColor(0xffaaa5a5);

    private static final Identifier BG_LOCATION = Identifier.fromNamespaceAndPath(VeganMod.MOD_ID, "textures/gui/kiln.png");
    private static final Identifier LIT_PROGRESS_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier BURN_PROGRESS_SPRITE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
}
