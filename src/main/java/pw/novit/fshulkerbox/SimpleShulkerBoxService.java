package pw.novit.fshulkerbox;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * @author _Novit_ (novitpw)
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SimpleShulkerBoxService implements ShulkerBoxService {

    Set<UUID> enabledAutoLoot = new HashSet<>();

    @Override
    public boolean autoLootEnabled(@NotNull Player player) {
        return enabledAutoLoot.contains(player.getUniqueId());
    }

    @Override
    public boolean toggleAutoLoot(@NotNull Player player) {
        val uniqueId = player.getUniqueId();

        val state = autoLootEnabled(player);
        if (state) {
            enabledAutoLoot.remove(uniqueId);
        } else {
            enabledAutoLoot.add(uniqueId);
        }

        return !state;
    }

    @Override
    public boolean tryOpenShulkerBox(@NotNull Player player) {
        // Допустим, игрок в режиме PvP. Тут же можно отправить ему сообщение.
        val state = player.isFlying();
        if (state) {
            player.sendMessage(Component.text("Shulker cannot be opened while you are in a flying state."));
        }

        return !state;
    }
}
