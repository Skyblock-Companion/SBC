// SPDX-License-Identifier: GPL-3.0-only
package io.muzy.sbc.mc.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.4 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.arguments.ArgumentType;
import io.muzy.sbc.core.Safe;
import net.minecraft.commands.arguments.SerializableArgument;
import org.spongepowered.asm.mixin.injection.At;
*///?}

// before a command goes to the server the game looks for words it has to sign. since 26.4 it throws there on any
// argument thats not one of its own, and ours (and every other mods) are plain brigadier ones. so a command we only
// suggest for, like /warp forge, closed the game when the server doesnt list it itself. ours are never signed
@Mixin(targets = "net.minecraft.network.chat.SignableCommand$1")
public abstract class PassedOnCommandMixin {
    //? if >=26.4 {
    /*@WrapOperation(method = "accept", at = @At(value = "INVOKE", target = "Lnet/minecraft/commands/arguments/SerializableArgument;unwrapOrThrow(Lcom/mojang/brigadier/arguments/ArgumentType;)Lnet/minecraft/commands/arguments/SerializableArgument;"))
    private SerializableArgument<?> sbc$notOneOfTheGames(ArgumentType<?> type, Operation<SerializableArgument<?>> original) {
        boolean theGames = true;
        try {
            theGames = type instanceof SerializableArgument.BrigadierWrapper<?>;
        } catch (Throwable t) {
            Safe.caught("PassedOnCommandMixin.notOneOfTheGames", t);
        }
        return theGames ? original.call(type) : null;
    }
    *///?}
}
