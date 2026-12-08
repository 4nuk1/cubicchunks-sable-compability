package dev.compat.bccsablecompat;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;

@EventBusSubscriber(modid = BccSableCompat.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class ItemDropBridge {
    private static final List<String> API_CLASSES = List.of(
            "dev.ryanhcode.sable_companion.SableCompanion",
            "dev.ryanhcode.sablecompanion.SableCompanion",
            "dev.ryanhcode.sable_companion.api.SableCompanion",
            "dev.ryanhcode.sablecompanion.api.SableCompanion"
    );

    private static boolean apiLookupReported;

    private ItemDropBridge() {}

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof ItemEntity item)) return;
        if (!(event.getLevel() instanceof Level level)) return;
        if (level.isClientSide()) return;
        if (!ModList.get().isLoaded("bettercubicchunks")) return;
        if (!ModList.get().isLoaded("sable")) return;

        Vec3 before = item.position();
        Vec3 after = projectOutOfSubLevel(level, before);
        if (after == null || after.distanceToSqr(before) < 1.0E-8) return;

        item.setPos(after.x, after.y, after.z);
        BccSableCompat.LOGGER.debug(
                "Projected Sable item drop from plot coordinates {} to world coordinates {}",
                before, after
        );
    }

    /**
     * Uses Sable Companion reflectively so the compatibility jar does not
     * hard-link against a particular Companion API package/version.
     */
    private static Vec3 projectOutOfSubLevel(Level level, Vec3 position) {
        for (String className : API_CLASSES) {
            try {
                Class<?> apiClass = Class.forName(className, false, ItemDropBridge.class.getClassLoader());
                Object api = findApiInstance(apiClass);

                for (Method method : apiClass.getMethods()) {
                    if (!method.getName().equals("projectOutOfSubLevel")) continue;
                    if (method.getParameterCount() != 2) continue;
                    Class<?>[] parameters = method.getParameterTypes();
                    if (!parameters[0].isAssignableFrom(level.getClass())
                            && !parameters[0].isAssignableFrom(Level.class)) continue;
                    if (!parameters[1].isAssignableFrom(Vec3.class)) continue;

                    Object receiver = Modifier.isStatic(method.getModifiers()) ? null : api;
                    Object result = method.invoke(receiver, level, position);
                    if (result instanceof Vec3 projected) return projected;
                }
            } catch (ClassNotFoundException ignored) {
                // Try the next known API package.
            } catch (ReflectiveOperationException | LinkageError exception) {
                BccSableCompat.LOGGER.error("Could not call Sable Companion position projection", exception);
                return null;
            }
        }

        if (!apiLookupReported) {
            apiLookupReported = true;
            BccSableCompat.LOGGER.error(
                    "Sable Companion API class was not found. Item-drop projection is inactive. "
                    + "Please provide the Sable Companion jar or its exact API package."
            );
        }
        return null;
    }

    private static Object findApiInstance(Class<?> apiClass) throws ReflectiveOperationException {
        try {
            Field instance = apiClass.getField("INSTANCE");
            return instance.get(null);
        } catch (NoSuchFieldException ignored) {
            return null;
        }
    }
}
