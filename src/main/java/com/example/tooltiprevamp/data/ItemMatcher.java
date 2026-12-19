package com.example.tooltiprevamp.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;

public record ItemMatcher(boolean tag, ResourceLocation id, ResourceLocation potion, String component, boolean modded) {

    public static ItemMatcher parse(JsonElement element) {
        String item = null;
        String potion = null;
        String component = null;
        boolean modded = false;

        if (element.isJsonPrimitive()) {
            item = element.getAsString();
        } else {
            JsonObject obj = element.getAsJsonObject();
            item = GsonHelper.getAsString(obj, "item", null);
            potion = GsonHelper.getAsString(obj, "potion", null);
            component = GsonHelper.getAsString(obj, "component", null);
            modded = GsonHelper.getAsBoolean(obj, "modded", false);
        }

        if (item == null && component == null) {
            throw new JsonSyntaxException("An item matcher must define either 'item' or 'component'");
        }
        if (component != null && !ModdedContent.isSupportedComponent(component)) {
            throw new JsonSyntaxException("Unknown item component matcher: " + component);
        }

        boolean tag = item != null && item.startsWith("#");
        ResourceLocation id = item == null ? null : ResourceLocation.parse(tag ? item.substring(1) : item);
        return new ItemMatcher(tag, id, potion == null ? null : ResourceLocation.parse(potion), component, modded);
    }

    public boolean test(ItemStack stack) {
        if (stack.isEmpty()) return false;

        if (id != null) {
            boolean matches = tag
                    ? stack.is(TagKey.create(Registries.ITEM, id))
                    : BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(id);
            if (!matches) return false;
        }

        if (component != null && !ModdedContent.hasComponent(stack, component)) return false;
        if (modded && !ModdedContent.isModdedItem(stack)) return false;

        if (potion == null) return true;
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.potion().map(holder -> holder.is(potion)).orElse(false);
    }
}
