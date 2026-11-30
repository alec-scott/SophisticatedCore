package net.p3pp3rf1y.sophisticatedcore.port.registry;

import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * A registered entry. Unlike NeoForge, registration is immediate (Fabric registries are open while the mod
 * initializer runs), so get() is valid as soon as the holder exists.
 */
public class DeferredHolder<R, T extends R> implements Supplier<T> {
   private final ResourceKey<R> key;
   private final T value;

   public DeferredHolder(ResourceKey<R> key, T value) {
      this.key = key;
      this.value = value;
   }

   @Override
   public T get() {
      return this.value;
   }

   public T value() {
      return this.value;
   }

   public ResourceKey<R> getKey() {
      return this.key;
   }

   public Identifier getId() {
      return this.key.identifier();
   }
}
