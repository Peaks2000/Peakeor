/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package peakeordevelopment.peakeorclient.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import peakeordevelopment.peakeorclient.commands.Commands;
import peakeordevelopment.peakeorclient.systems.config.Config;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.SuggestionBox;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.concurrent.CompletableFuture;

import static peakeordevelopment.peakeorclient.PeakeorClient.mc;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin {
    @Shadow
    private @Nullable SuggestionBox.Result currentParse;

    @Shadow
    private boolean currentParseIsCommand;

    @Shadow
    @Final
    private EditBox input;

    @Shadow
    private CommandSuggestions.SuggestionsList suggestions;

    @Shadow
    private boolean keepSuggestions;

    @Shadow
    private @Nullable CompletableFuture<Suggestions> pendingSuggestions;

    @Shadow
    protected abstract void updateUsageInfo(ParseResults<? extends SuggestionContext> currentParse, Suggestions suggestions);

    @Inject(method = "updateCommandInfo",
        at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/StringReader;canRead()Z", remap = false),
        cancellable = true
    )
    public void onRefresh(CallbackInfo ci, @Local(name = "reader") StringReader reader) {
        String prefix = Config.get().prefix.get();
        int length = prefix.length();

        if (mc.getConnection() != null && reader.canRead(length) && reader.getString().startsWith(prefix, reader.getCursor())) {
            reader.setCursor(reader.getCursor() + length);

            if (this.currentParse == null) {
                this.currentParse = SuggestionBoxAccessor.peakeor$create(Commands.DISPATCHER)
                    .parse(reader, mc.getConnection().getSuggestionsProvider());
                this.currentParseIsCommand = true;
            }

            int cursor = input.getCursorPosition();
            if (cursor >= length && (this.suggestions == null || !this.keepSuggestions)) {
                var parse = this.currentParse;
                var pending = parse.computeSuggestions(cursor);
                this.pendingSuggestions = pending;
                pending.thenAccept(suggestions -> {
                    if (this.pendingSuggestions == pending) this.updateUsageInfo(parse.parseResults(), suggestions);
                });
            }

            ci.cancel();
        }
    }
}
