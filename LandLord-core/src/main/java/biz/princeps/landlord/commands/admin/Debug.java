package biz.princeps.landlord.commands.admin;

import biz.princeps.landlord.api.ILandLord;
import biz.princeps.lib.command.Arguments;
import biz.princeps.lib.command.Properties;
import biz.princeps.lib.command.SubCommand;
import biz.princeps.lib.debug.DebugInfo;
import com.google.common.collect.Sets;

import java.util.Arrays;
import java.util.Collections;

public class Debug extends SubCommand {

    private final ILandLord plugin;

    public Debug(ILandLord plugin) {
        super("debug",
                "/ll debug",
                Sets.newHashSet(Arrays.asList("landlord.admin")),
                Collections.emptySet());
        this.plugin = plugin;
    }

    @Override
    public void onCommand(Properties properties, Arguments arguments) {
        DebugInfo.dispatch(properties.getCommandSender(), plugin);
    }

}
