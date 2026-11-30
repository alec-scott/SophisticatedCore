package net.p3pp3rf1y.sophisticatedcore.mixin;

import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.Identifier;
import net.p3pp3rf1y.sophisticatedcore.port.registry.RegistryAliases;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Implements NeoForge's Registry#addAlias (used for the old render_info_tag data component name). */
@Mixin(MappedRegistry.class)
public abstract class MixinMappedRegistry<T> {
	@ModifyVariable(method = "get(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true)
	private Identifier sophisticatedcore$aliasGet(Identifier name) {
		return RegistryAliases.resolve(((MappedRegistry<?>) (Object) this).key(), name);
	}

	@ModifyVariable(method = "getValue(Lnet/minecraft/resources/Identifier;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true)
	private Identifier sophisticatedcore$aliasGetValue(Identifier name) {
		return RegistryAliases.resolve(((MappedRegistry<?>) (Object) this).key(), name);
	}

	@ModifyVariable(method = "containsKey(Lnet/minecraft/resources/Identifier;)Z", at = @At("HEAD"), argsOnly = true)
	private Identifier sophisticatedcore$aliasContainsKey(Identifier name) {
		return RegistryAliases.resolve(((MappedRegistry<?>) (Object) this).key(), name);
	}
}
