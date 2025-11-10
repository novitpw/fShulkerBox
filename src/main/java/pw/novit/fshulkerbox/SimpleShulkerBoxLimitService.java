package pw.novit.fshulkerbox;

import java.util.Set;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * @author _Novit_ (novitpw)
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SimpleShulkerBoxLimitService implements ShulkerBoxLimitService {
    Set<Material> blacklist = Set.of(Material.STICK, Material.STONE_SWORD);
    Set<String> commandBlacklist = Set.of("testshulker");

    @Override
    public int getMaxShulkerBoxes(@NotNull Player player) {
        return 3;
    }

    @Override
    public boolean isMaterialBlacklisted(@NotNull Material material) {
        return blacklist.contains(material);
    }

    @Override
    public boolean isCommandBlacklisted(@NotNull String command) {
        return commandBlacklist.contains(command.toLowerCase());
    }

}
