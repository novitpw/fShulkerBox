package pw.novit.fshulkerbox.listener;

import java.util.Collections;
import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryInteractEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.meta.BlockStateMeta;
import pw.novit.fshulkerbox.ShulkerBoxRegistry;
import pw.novit.fshulkerbox.ShulkerBoxService;

/**
 * @author _Novit_ (novitpw)
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class ShulkerBoxOpenListener implements Listener {

    ShulkerBoxService shulkerBoxService;
    ShulkerBoxRegistry shulkerBoxRegistry;

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteractAir(PlayerInteractEvent event) {
        if (event.getClickedBlock() != null) return;
        if (event.getAction() != Action.RIGHT_CLICK_AIR) return;
        val clickedItem = event.getItem();
        if (clickedItem == null) return;
        if (clickedItem.getType().isAir()) return;

        if (!Tag.SHULKER_BOXES.isTagged(clickedItem.getType())) return;
        if (!shulkerBoxService.tryOpenShulkerBox(event.getPlayer())) return;

        val meta = (BlockStateMeta) clickedItem.getItemMeta();
        val shulkerBox = (ShulkerBox) meta.getBlockState();

        val player = event.getPlayer();
        player.closeInventory(InventoryCloseEvent.Reason.OPEN_NEW);

        shulkerBoxRegistry.add(player.getUniqueId(), clickedItem);
        player.openInventory(shulkerBox.getInventory());
        player.playSound(player, Sound.BLOCK_SHULKER_BOX_OPEN,
                1f, 1f);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (checkMove(event, Collections.singleton(event.getRawSlot()))) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (checkMove(event, event.getRawSlots())) {
            event.setCancelled(true);
        }
    }

    private boolean checkMove(InventoryInteractEvent event, Set<Integer> slots) {
        val view = event.getView();

        for (val slot : slots) {
            val inventory = view.getInventory(slot);
            if (inventory == null || !(inventory.getHolder() instanceof Player player)) continue;

            val item = view.getItem(slot);
            if (item == null) continue;

            if (!Tag.SHULKER_BOXES.isTagged(item.getType())) continue;

            if (shulkerBoxRegistry.contains(player.getUniqueId())) {
                return true;
            }
        }

        return false;
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onBlockPlace(BlockPlaceEvent event) {
        val player = event.getPlayer();
        if (shulkerBoxRegistry.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClose(InventoryCloseEvent event) {
        val player = (Player) event.getPlayer();
        save(player, event.getInventory());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onQuit(PlayerQuitEvent event) {
        val player = event.getPlayer();
        save(player, player.getOpenInventory().getTopInventory());
    }

    private void save(Player player, Inventory inventory) {
        if (inventory.getHolder() != null) return; // zaschita

        val shulkerBoxItem = shulkerBoxRegistry.remove(player.getUniqueId());
        if (shulkerBoxItem == null) return;

        if (player.isConnected()) {
            player.playSound(player, Sound.BLOCK_SHULKER_BOX_CLOSE,
                    1f, 1f);
        }

        if (!(shulkerBoxItem.getItemMeta() instanceof BlockStateMeta blockStateMeta)) return;
        val blockState = blockStateMeta.getBlockState();
        if (!(blockState instanceof ShulkerBox shulkerBox)) return;

        shulkerBox.getInventory().setStorageContents(inventory.getStorageContents());
        blockStateMeta.setBlockState(shulkerBox);
        shulkerBoxItem.setItemMeta(blockStateMeta);
    }
}
