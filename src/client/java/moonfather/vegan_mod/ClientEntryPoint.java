package moonfather.vegan_mod;

import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;
import moonfather.vegan_mod.blocks.DryingRackBlockEntityRenderer;
import moonfather.vegan_mod.blocks.KilnMenu;
import moonfather.vegan_mod.blocks.KilnScreen;
import moonfather.vegan_mod.changes.FurnaceTooltipHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;

public class ClientEntryPoint implements ClientModInitializer
{
    private MenuScreens.ScreenConstructor<?,?> constr;

    @Override
	public void onInitializeClient()
	{
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
        ConfigScreenFactoryRegistry.INSTANCE.register(VeganMod.MOD_ID, ConfigurationScreen::new);
        ItemTooltipCallback.EVENT.register(FurnaceTooltipHandler::onTooltip);
        //BlockEntityRenderers.register(VeganMod.Blocks.DRYING_RACK_BLOCK_ENTITY, DryingRackBlockEntityRenderer::new);
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, VeganMod.Blocks.DRYING_RACK_BE_KEY, new DryingRackBlockEntityRenderer.Constructor());

        //MenuScreens.register(VeganMod.Blocks.KILN_MENU_TYPE, KilnScreen::new);
        Registry.register( BuiltInClientRegistries.MENU_SCREEN, KilnMenu.REGISTRY_ID, new KilnScreen.Constructor() ); // The registry object name must match the menu type name exactly.
    }
}