package pw.novit.fshulkerbox.listener;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Tag;
import org.bukkit.entity.Player;
import org.bukkit.event.Event.Result;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import pw.novit.fshulkerbox.ShulkerBoxLimitService;
import pw.novit.fshulkerbox.ShulkerBoxRegistry;

/**
 * @author _Novit_ (novitpw)
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class ShulkerBoxLimitListener implements Listener {

    ShulkerBoxRegistry shulkerBoxRegistry;
    ShulkerBoxLimitService shulkerBoxLimitService;

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPreprocessCommand(PlayerCommandPreprocessEvent event) {
        if (!shulkerBoxRegistry.contains(event.getPlayer().getUniqueId())) return;

        String command = event.getMessage().substring(1);

        val spaceSeparator = command.indexOf(' ');
        if (spaceSeparator != -1) {
            command = command.substring(0, spaceSeparator);
        }

        if (shulkerBoxLimitService.isCommandBlacklisted(command)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        // todo: Обработка, если отменить то предмет дублируется из-за приколов баккита и маинкрафта
//        val clicked = event.getCurrentItem();
//        if (clicked == null || !Tag.SHULKER_BOXES.isTagged(clicked.getType())) return;
//
//        if (!allowMoreShulkers(player)) {
//            event.setCancelled(true);
//        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        val oldCursor = event.getOldCursor();
        if (!Tag.SHULKER_BOXES.isTagged(oldCursor.getType())) return;

        val added = event.getNewItems().values().stream()
                .filter(item -> Tag.SHULKER_BOXES.isTagged(item.getType()))
                .mapToInt(ItemStack::getAmount)
                .sum();

        val current = countShulkers(player.getInventory());
        if (current + added > shulkerBoxLimitService.getMaxShulkerBoxes(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        val item = event.getItem().getItemStack();
        if (!Tag.SHULKER_BOXES.isTagged(item.getType())) return;

        if (!allowMoreShulkers(player)) {
            event.setCancelled(true);
        }
    }

    private boolean allowMoreShulkers(Player player) {
        val shulkerCount = countShulkers(player.getInventory());
        return shulkerCount < shulkerBoxLimitService.getMaxShulkerBoxes(player);
    }

    private int countShulkers(Inventory inventory) {
        int count = 0;
        for (val item : inventory.getContents()) {
            if (item == null || item == ItemStack.empty()) continue;
            if (Tag.SHULKER_BOXES.isTagged(item.getType())) {
                count += item.getAmount();
            }
        }
        return count;
    }

}
