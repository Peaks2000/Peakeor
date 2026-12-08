/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package peakeordevelopment.peakeorclient.utils.misc;

import com.mojang.authlib.GameProfile;
import peakeordevelopment.peakeorclient.PeakeorClient;
import peakeordevelopment.peakeorclient.utils.PreInit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.commands.SuggestionBox;

import java.util.UUID;

import static peakeordevelopment.peakeorclient.PeakeorClient.mc;

public class FakeClientPlayer {
    private static ClientLevel world;
    private static RemotePlayer player;
    private static PlayerInfo playerListEntry;

    private static UUID lastId;
    private static boolean needsNewEntry;

    private FakeClientPlayer() {
    }

    @PreInit
    public static void init() {
        PeakeorClient.EVENT_BUS.subscribe(FakeClientPlayer.class);
    }

    public static RemotePlayer getPlayer() {
        UUID id = mc.getUser().getProfileId();

        if (player == null || (!id.equals(lastId))) {
            if (world == null) {
                world = new ClientLevel(
                    new ClientPacketListener(mc, new Connection(PacketFlow.CLIENTBOUND), new CommonListenerCookie(
                        null,
                        new GameProfile(mc.getUser().getProfileId(), mc.getUser().getName()),
                        null,
                        null,
                        null,
                        null,
                        mc.getCurrentServer(),
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        false,
                        SuggestionBox.EMPTY)
                    ),
                    new ClientLevel.ClientLevelData(Difficulty.NORMAL, false, false),
                    Level.OVERWORLD,
                    VanillaRegistries.createWorldLookup()
                        .lookupOrThrow(Registries.DIMENSION_TYPE)
                        .getOrThrow(BuiltinDimensionTypes.OVERWORLD),
                    1,
                    1,
                    null,
                    63
                );
            }

            player = new RemotePlayer(world, new GameProfile(id, mc.getUser().getName()));

            lastId = id;
            needsNewEntry = true;
        }

        return player;
    }

    public static PlayerInfo getPlayerListEntry() {
        if (playerListEntry == null || needsNewEntry) {
            playerListEntry = new PlayerInfo(new GameProfile(lastId, mc.getUser().getName()), false);
            needsNewEntry = false;
        }

        return playerListEntry;
    }
}
