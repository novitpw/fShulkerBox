package pw.novit.fshulkerbox;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.concurrent.NotThreadSafe;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * @author _Novit_ (novitpw)
 */
@NotThreadSafe
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SimpleShulkerBoxRegistry implements ShulkerBoxRegistry {

    Map<UUID, ItemStack> shulkerBoxes = new Object2ObjectOpenHashMap<>();

    @Override
    public boolean contains(@NotNull UUID uniqueId) {
        return shulkerBoxes.containsKey(uniqueId);
    }

    @Override
    public void add(@NotNull UUID uniqueId, @NotNull ItemStack itemStack) {
        shulkerBoxes.put(uniqueId, itemStack);
    }

    @Override
    public @Nullable ItemStack remove(@NotNull UUID uniqueId) {
        return shulkerBoxes.remove(uniqueId);
    }
}
