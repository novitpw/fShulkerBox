package pw.novit.fshulkerbox.listener;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Tag;
import org.bukkit.block.ShulkerBox;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;

/**
 * @author _Novit_ (novitpw)
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class SlulkerBoxQuitListener implements Listener {

    // Приоритет HIGH, потому что событие слушается
    // с приоритетом LOWEST в ShulkerBoxOpenListener, сохраняя открытый шалкер в инве.
    @EventHandler(priority = EventPriority.HIGH)
    public void onQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        val playerInventory = player.getInventory();

        val quitLocation = player.getLocation();

        for (int i = 0; i < playerInventory.getSize(); i++) {
            val invItem = playerInventory.getItem(i);
            if (invItem == null || !Tag.SHULKER_BOXES.isTagged(invItem.getType())) continue;

            if (!(invItem.getItemMeta() instanceof BlockStateMeta blockStateMeta)) continue;
            if (!(blockStateMeta.getBlockState() instanceof ShulkerBox shulkerBox)) continue;

            val inventory = shulkerBox.getInventory();
            if (inventory.isEmpty()) continue;

            playerInventory.setItem(i, ItemStack.empty());
            quitLocation.getWorld().dropItem(quitLocation, invItem);
        }
    }

}
