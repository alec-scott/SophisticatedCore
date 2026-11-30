package net.p3pp3rf1y.sophisticatedcore.port.capabilities;

import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** Replacement for NeoForge EntityCapability. Entities have no Fabric lookup, so providers are purely local. */
public final class EntityCapability<T> {
   private final Function<Entity, T> resolver;

   EntityCapability(Function<Entity, T> resolver) {
      this.resolver = resolver;
   }

   @Nullable
   public T find(Entity entity) {
      return this.resolver.apply(entity);
   }
}
