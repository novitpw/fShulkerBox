package pw.novit.fshulkerbox.utils;

import lombok.experimental.UtilityClass;
import lombok.val;
import org.bukkit.Location;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * @author _Novit_ (novitpw)
 */
@UtilityClass
public class InventoryUtils {

    public void addItems(
            @NotNull Location location,
            @NotNull Inventory inventory,
            @NotNull ItemStack @NotNull... items
    ) {
        val droppedItems = inventory.addItem(items);

        for (val droppedItem : droppedItems.values()) {
            location.getWorld().dropItem(location, droppedItem);
        }
    }

}
