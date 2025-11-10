package pw.novit.fshulkerbox;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * @author _Novit_ (novitpw)
 */
public interface ShulkerBoxLimitService {

    int getMaxShulkerBoxes(@NotNull Player player);

    default boolean isItemBlacklisted(@NotNull ItemStack itemStack) {
        return isMaterialBlacklisted(itemStack.getType());
    }

    boolean isMaterialBlacklisted(@NotNull Material material);

    boolean isCommandBlacklisted(@NotNull String command);

}
