package peakeordevelopment.peakeorclient.mixin;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.SuggestionBox;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.protocol.game.ClientboundCommandsPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SuggestionBox.class)
public interface SuggestionBoxAccessor {
    @Invoker("<init>")
    static SuggestionBox peakeor$create(CommandDispatcher<SuggestionContext> dispatcher) {
        throw new AssertionError();
    }

    @Accessor("COMMAND_NODE_BUILDER")
    static ClientboundCommandsPacket.NodeBuilder<SuggestionContext> peakeor$getCommandNodeBuilder() {
        throw new AssertionError();
    }
}
