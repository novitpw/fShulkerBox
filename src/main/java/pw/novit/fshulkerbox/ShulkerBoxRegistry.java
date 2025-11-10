package pw.novit.fshulkerbox;

import java.util.UUID;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Реестр, предназначенный для временного хранения открытых шалкер-боксов.
 *
 * @author _Novit_ (novitpw)
 */
public interface ShulkerBoxRegistry {

    boolean contains(@NotNull UUID uniqueId);

    void add(@NotNull UUID uniqueId, @NotNull ItemStack itemStack);

    @Nullable ItemStack remove(@NotNull UUID uniqueId);

}
