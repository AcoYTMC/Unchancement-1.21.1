package net.acoyt.unchancement.impl.util;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.function.ValueLists;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public class UnUtil {
    private static <T> T[] validate(ToIntFunction<T> valueToIndexFunction, T[] values) {
        int i = values.length;
        if (i == 0) {
            throw new IllegalArgumentException("Empty value list");
        } else {
            T[] objects = values.clone();
            Arrays.fill(objects, null);

            for (T object : values) {
                int j = valueToIndexFunction.applyAsInt(object);
                if (j < 0 || j >= i) {
                    throw new IllegalArgumentException("Values are not continous, found index " + j + " for value " + object);
                }

                T object2 = objects[j];
                if (object2 != null) {
                    throw new IllegalArgumentException("Duplicate entry on id " + j + ": current=" + object + ", previous=" + object2);
                }

                objects[j] = object;
            }

            for (int k = 0; k < i; k++) {
                if (objects[k] == null) {
                    throw new IllegalArgumentException("Missing value at index: " + k);
                }
            }

            return objects;
        }
    }

    public static <T> IntFunction<T> createIndexToValueFunction(
            ToIntFunction<T> valueToIndexFunction, T[] values, ValueLists.OutOfBoundsHandling outOfBoundsHandling
    ) {
        T[] objects = validate(valueToIndexFunction, values);
        int i = objects.length;

        return switch (outOfBoundsHandling) {
            case ZERO -> {
                T object = objects[0];
                yield index -> index >= 0 && index < i ? objects[index] : object;
            }
            case WRAP -> index -> objects[MathHelper.floorMod(index, i)];
            case CLAMP -> index -> objects[MathHelper.clamp(index, 0, i - 1)];
        };
    }

    public static boolean isGroundedOrAirborne(LivingEntity living, boolean allowWater) {
        if (living instanceof PlayerEntity player && player.getAbilities().flying) {
            return false;
        }

        if (!allowWater) {
            if (living.isTouchingWater() || living.isSwimming()) {
                return false;
            }
        }

        return !living.isFallFlying() && !living.hasVehicle() && !living.isClimbing();
    }

    public static boolean isGroundedOrAirborne(LivingEntity living) {
        return isGroundedOrAirborne(living, false);
    }

    public static List<ItemStack> getArmorItems(LivingEntity entity) {
        List<ItemStack> stacks = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.isArmorSlot()) {
                stacks.add(entity.getEquippedStack(slot));
            }
        }

        return stacks;
    }
}
