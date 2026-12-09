package com.mgen256.al.mixin.client;

import com.mgen256.al.CommonConstants;
import java.util.List;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenSearchBarBehavior {
    @Shadow private static CreativeModeTab selectedTab;

    @Redirect(
            method = "showTab",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/EditBox;setVisible(Z)V"))
    private void additionalLights$showSearchBox(final EditBox searchBox, final boolean visible) {
        searchBox.setVisible(visible || additionalLights$isAdditionalLightsTab(selectedTab));
    }

    @Redirect(
            method = {
                "keyPressed",
                "charTyped",
                "preeditUpdated",
                "setInitialFocus()V",
                "lambda$init$0",
                "refreshCurrentTabContents"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/item/CreativeModeTab;getType()Lnet/minecraft/world/item/CreativeModeTab$Type;"))
    private CreativeModeTab.Type additionalLights$useSearchInput(final CreativeModeTab tab) {
        return additionalLights$isAdditionalLightsTab(tab) ? CreativeModeTab.Type.SEARCH : tab.getType();
    }

    @Redirect(
            method = "refreshSearchResults",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/searchtree/SearchTree;search(Ljava/lang/String;)Ljava/util/List;"))
    private List<ItemStack> additionalLights$filterSearchResults(final SearchTree<ItemStack> tree, final String query) {
        final List<ItemStack> results = tree.search(query);
        return additionalLights$isAdditionalLightsTab(selectedTab)
                ? results.stream().filter(selectedTab::contains).toList()
                : results;
    }

    private static boolean additionalLights$isAdditionalLightsTab(final CreativeModeTab tab) {
        if (tab == null) {
            return false;
        }

        Identifier key = BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
        if (key == null) {
            return false;
        }

        return CommonConstants.MOD_ID.equals(key.getNamespace());
    }
}
