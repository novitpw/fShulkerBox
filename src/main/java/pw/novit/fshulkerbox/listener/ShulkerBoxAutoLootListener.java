package pw.novit.fshulkerbox.listener;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.ShulkerBox;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerAttemptPickupItemEvent;
import org.bukkit.inventory.meta.BlockStateMeta;
import pw.novit.fshulkerbox.ShulkerBoxLimitService;
import pw.novit.fshulkerbox.ShulkerBoxRegistry;
import pw.novit.fshulkerbox.ShulkerBoxService;
import pw.novit.fshulkerbox.utils.InventoryUtils;

/**
 * @author _Novit_ (novitpw)
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class ShulkerBoxAutoLootListener implements Listener {

    ShulkerBoxService shulkerBoxService;
    ShulkerBoxRegistry shulkerBoxRegistry;
    ShulkerBoxLimitService shulkerBoxLimitService;

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPickup(PlayerAttemptPickupItemEvent event) {
        val player = event.getPlayer();
        if (!shulkerBoxService.autoLootEnabled(player)) return;

        val item = event.getItem();
        val itemStack = item.getItemStack();
        val itemType = itemStack.getType();

        if (Tag.SHULKER_BOXES.isTagged(itemType)) return;
        if (shulkerBoxLimitService.isMaterialBlacklisted(itemType)) return;

        val playerLocation = player.getLocation();
        val playerInventory = player.getInventory();

        for (int i = 0; i < playerInventory.getSize(); i++) {
            val invItem = playerInventory.getItem(i);
            if (invItem == null || !Tag.SHULKER_BOXES.isTagged(invItem.getType())) continue;

            if (shulkerBoxRegistry.contains(player.getUniqueId())) {
                // Обработка закрытия инвентаря есть в SlulkerBoxOpenListener.
                player.closeInventory();
                // Предмет поднимется на следующий тик.
                continue;
            }

            if (!(invItem.getItemMeta() instanceof BlockStateMeta blockStateMeta)) continue;
            if (!(blockStateMeta.getBlockState() instanceof ShulkerBox shulkerBox)) continue;

            val inventory = shulkerBox.getInventory();
            if (inventory.firstEmpty() == -1) continue;

            InventoryUtils.addItems(playerLocation, inventory, itemStack);

            shulkerBox.getInventory().setStorageContents(inventory.getStorageContents());
            blockStateMeta.setBlockState(shulkerBox);
            invItem.setItemMeta(blockStateMeta);

            item.remove();
            event.setCancelled(true);

            player.playSound(playerLocation, Sound.ENTITY_ITEM_PICKUP, 1f, 1f);

            // Собирать должен только один шалкер.
            break;
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryPickupItem(InventoryPickupItemEvent event) {
        val itemStack = event.getItem().getItemStack();
        if (!Tag.SHULKER_BOXES.isTagged(itemStack.getType())) return;

        val inventoryType = event.getInventory().getType();
        if (inventoryType != InventoryType.PLAYER) {
            event.setCancelled(true);
        }
    }

}
