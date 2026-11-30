package net.p3pp3rf1y.sophisticatedcore.port.transfer;

import net.p3pp3rf1y.sophisticatedcore.port.transfer.resource.Resource;

@FunctionalInterface
public interface IndexModifier<T extends Resource> {
   void set(int index, T resource, int amount);
}
