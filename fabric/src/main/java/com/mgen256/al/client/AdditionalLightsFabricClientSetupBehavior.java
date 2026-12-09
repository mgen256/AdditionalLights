package com.mgen256.al.client;

import com.mgen256.al.client.color.ItemTextureColorCacheCore;
import com.mgen256.al.client.color.ItemTextureColorCacheReloadListenerCore;
import com.mgen256.al.client.fire.FireSurfaceAtlasSourceCore;
import com.mgen256.al.client.gui.CreativeTabOrderToggleBehavior;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.Registry;
import net.minecraft.server.packs.PackType;

public final class AdditionalLightsFabricClientSetupBehavior implements ClientModInitializer {
    private static final Map<Screen, Button> ORDER_TOGGLE_BUTTONS = new WeakHashMap<>();
    private static final Map<Screen, Button> COLOR_SORT_BUTTONS = new WeakHashMap<>();

    @Override
    public void onInitializeClient() {
        Registry.register(
                BuiltInClientRegistries.SPRITE_SOURCE_TYPE,
                FireSurfaceAtlasSourceCore.TYPE_ID,
                FireSurfaceAtlasSourceCore.CODEC);

        ResourceLoader.get(PackType.CLIENT_RESOURCES)
                .registerReloadListener(
                        ItemTextureColorCacheCore.RELOAD_LISTENER_ID, new ItemTextureColorCacheReloadListenerCore());

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof CreativeModeInventoryScreen creativeScreen)) {
                return;
            }

            Button orderToggleButton =
                    ORDER_TOGGLE_BUTTONS.computeIfAbsent(
                            screen, unusedScreen -> CreativeTabOrderToggleBehavior.createButton(creativeScreen));

            Button colorSortButton =
                    COLOR_SORT_BUTTONS.computeIfAbsent(
                            screen, unusedScreen -> CreativeTabOrderToggleBehavior.createColorSortButton(creativeScreen));

            ScreenEvents.beforeExtract(screen).register(
                    (currentScreen, graphics) -> updateCreativeTabWidgets(
                            creativeScreen, orderToggleButton, colorSortButton));
            ScreenEvents.remove(screen).register(
                    removedScreen -> {
                        ORDER_TOGGLE_BUTTONS.remove(removedScreen);
                        COLOR_SORT_BUTTONS.remove(removedScreen);
                    });

            updateCreativeTabWidgets(creativeScreen, orderToggleButton, colorSortButton);
        });
    }

    private static void updateCreativeTabWidgets(
            final CreativeModeInventoryScreen screen, final Button orderButton, final Button colorButton) {
        final var widgets = Screens.getWidgets(screen);
        if (!widgets.contains(orderButton)) {
            widgets.add(orderButton);
        }
        if (!widgets.contains(colorButton)) {
            widgets.add(colorButton);
        }
        CreativeTabOrderToggleBehavior.updateButton(screen, orderButton);
        CreativeTabOrderToggleBehavior.updateColorSortButton(screen, colorButton);
    }
}
