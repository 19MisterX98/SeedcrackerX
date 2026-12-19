package kaptainwutax.seedcrackerX.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.seedfinding.mccore.version.MCVersion;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.util.Log;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class VersionCommand extends ClientCommand {

    @Override
    public String getName() {
        return "version";
    }

    @Override
    public void build(LiteralArgumentBuilder<FabricClientCommandSource> builder) {
        builder.then(literal("26.4.1").executes(context -> this.setVersion(MCVersion.latest())));
        for (MCVersion version : MCVersion.values()) {
            if (version.isOlderThan(MCVersion.v1_8)) continue;
            builder.then(literal(version.name).executes(context -> this.setVersion(version)));
        }
    }

    private int setVersion(MCVersion version) {
        Config.get().setVersion(version);
        Config.save();
        ClientCommand.sendFeedback(Log.translate("version.setVersion") + " " + (version == MCVersion.latest() ? "26.4.1" : version.name) + ".", ChatFormatting.AQUA);
        return 0;
    }

}
