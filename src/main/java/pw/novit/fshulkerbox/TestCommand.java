package pw.novit.fshulkerbox;

import java.util.concurrent.ThreadLocalRandom;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/**
 * @author _Novit_ (novitpw)
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TestCommand extends Command {

    ShulkerBoxService shulkerBoxService;

    public TestCommand(ShulkerBoxService shulkerBoxService) {
        super("testshulker");

        this.shulkerBoxService = shulkerBoxService;
    }

    @Override
    public boolean execute(
            @NotNull CommandSender sender,
            @NotNull String command,
            @NotNull String @NotNull [] args
    ) {
        if (!(sender instanceof Player player)) return false;

        if (args.length == 0) {
            player.sendMessage(shulkerBoxService.toggleAutoLoot(player)
                    ? "Auto loot enabled"
                    : "Auto loot disabled");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "1" -> {
                val location = player.getLocation();

                val random = ThreadLocalRandom.current();
                val values = Material.values();

                for (int i = 0; i < 64; i++) {
                    val nextMaterial = values[random.nextInt(values.length)];
                    if (nextMaterial.isLegacy() || !nextMaterial.isItem()) continue;

                    location.getWorld().dropItem(location, new ItemStack(nextMaterial, 64));
                }
            }
            case "2" -> {
                val location = player.getLocation();
                val values = Tag.SHULKER_BOXES.getValues();
                for (val value : values) {
                    location.getWorld().dropItem(location, new ItemStack(value));
                }
            }
        }
        return true;
    }
}
