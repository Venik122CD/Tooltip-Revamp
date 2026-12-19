package com.example.tooltiprevamp.data;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;

public final class ModdedContent {
    private static final Set<String> COMPONENTS = Set.of("item", "food", "tool", "armor", "potion", "block", "durable");

    private ModdedContent() {}

    public static boolean isSupportedComponent(String component) {
        return COMPONENTS.contains(component);
    }

    public static boolean isModdedItem(ItemStack stack) {
        return isModded(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean isModdedBlock(BlockState state) {
        return isModded(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    public static boolean isModdedEntity(Entity entity) {
        return isModded(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
    }

    public static boolean hasComponent(ItemStack stack, String component) {
        return switch (component) {
            case "item" -> true;
            case "food" -> stack.get(DataComponents.FOOD) != null;
            case "tool" -> stack.get(DataComponents.TOOL) != null;
            case "armor" -> stack.getItem() instanceof ArmorItem;
            case "potion" -> stack.get(DataComponents.POTION_CONTENTS) != null;
            case "block" -> stack.getItem() instanceof BlockItem;
            case "durable" -> stack.isDamageableItem();
            default -> false;
        };
    }

    private static boolean isModded(ResourceLocation id) {
        return id != null && !"minecraft".equals(id.getNamespace());
    }
}
