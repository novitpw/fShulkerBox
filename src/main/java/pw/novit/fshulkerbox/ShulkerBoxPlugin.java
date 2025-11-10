package pw.novit.fshulkerbox;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.plugin.java.JavaPlugin;
import pw.novit.fshulkerbox.listener.ShulkerBoxAutoLootListener;
import pw.novit.fshulkerbox.listener.ShulkerBoxLimitListener;
import pw.novit.fshulkerbox.listener.ShulkerBoxOpenListener;
import pw.novit.fshulkerbox.listener.SlulkerBoxQuitListener;

/**
 * @author _Novit_ (novitpw)
 */
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShulkerBoxPlugin extends JavaPlugin {
    ShulkerBoxService shulkerBoxService = new SimpleShulkerBoxService();
    ShulkerBoxRegistry shulkerBoxRegistry = new SimpleShulkerBoxRegistry();
    ShulkerBoxLimitService shulkerBoxLimitService = new SimpleShulkerBoxLimitService();

    @Override
    public void onEnable() {
        getServer().getCommandMap().register("fshulkerbox",
                new TestCommand(shulkerBoxService));

        val pluginManager =  getServer().getPluginManager();
        pluginManager.registerEvents(new ShulkerBoxOpenListener(shulkerBoxService,
                shulkerBoxRegistry), this);
        pluginManager.registerEvents(new ShulkerBoxAutoLootListener(shulkerBoxService,
                shulkerBoxRegistry,
                shulkerBoxLimitService), this);
        pluginManager.registerEvents(new ShulkerBoxLimitListener(shulkerBoxRegistry,
                shulkerBoxLimitService), this);
        pluginManager.registerEvents(new SlulkerBoxQuitListener(), this);
    }
}
