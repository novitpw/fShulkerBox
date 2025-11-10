package pw.novit.fshulkerbox;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * @author _Novit_ (novitpw)
 */
public interface ShulkerBoxService {

    boolean autoLootEnabled(@NotNull Player player);

    boolean toggleAutoLoot(@NotNull Player player);

    boolean tryOpenShulkerBox(@NotNull Player player);

}
