/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package peakeordevelopment.peakeorclient.commands.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import peakeordevelopment.peakeorclient.commands.Command;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.world.level.GameType;

public class GamemodeCommand extends Command {
    public GamemodeCommand() {
        super("gamemode", "Changes your gamemode client-side.", "gm");
    }

    @Override
    public void build(LiteralArgumentBuilder<SuggestionContext> builder) {
        for (GameType gameMode : GameType.values()) {
            builder.then(literal(gameMode.getName()).executes(_ -> {
                mc.gameMode.setLocalMode(gameMode);
                return SINGLE_SUCCESS;
            }));
        }
    }
}
