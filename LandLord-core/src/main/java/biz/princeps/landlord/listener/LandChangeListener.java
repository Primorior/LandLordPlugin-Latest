package biz.princeps.landlord.listener;

import biz.princeps.lib.util.LegacyText;
import biz.princeps.lib.util.PlatformAudiences;
import biz.princeps.landlord.api.ILandLord;
import biz.princeps.landlord.api.events.LandChangeEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;

import java.time.Duration;
import java.util.function.BiConsumer;


public class LandChangeListener extends BasicListener {

    private final BiConsumer<String, Player> sendMessage;

    public LandChangeListener(ILandLord plugin) {
        super(plugin);
        MessageDisplay type = MessageDisplay.valueOf(plugin.getConfig().getString("LandMessage"));
        // that would be super cool with switch expressions :(
        switch (type) {
            case ActionBar:
                sendMessage = (message, player) -> PlatformAudiences.get().player(player)
                        .sendActionBar(LegacyText.toComponent(message));
                break;
            case Chat:
                sendMessage = (message, player) -> plugin.getLangManager().sendMessage(player, message);
                break;
            case Title:
                sendMessage = (message, player) -> PlatformAudiences.get().player(player).showTitle(Title.title(
                        message == null ? Component.empty() : LegacyText.toComponent(message), Component.empty(),
                        Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(3500), Duration.ofMillis(1000))));
                break;
            case Disabled:
            default:
                sendMessage = (message, player) -> {
                };
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.MONITOR)
    public void onLandChange(LandChangeEvent event) {
        if (event.getNewLand() == null) {
            // exited
            this.sendMessage.accept(event.getPreviousLand().getFarewellMessage(), event.getPlayer());
            return;
        }
        // entered
        this.sendMessage.accept(event.getNewLand().getGreetMessage(), event.getPlayer());
    }

}
