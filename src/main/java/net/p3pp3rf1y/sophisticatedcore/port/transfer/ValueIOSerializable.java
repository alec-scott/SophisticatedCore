package net.p3pp3rf1y.sophisticatedcore.port.transfer;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public interface ValueIOSerializable {
   void serialize(ValueOutput output);

   void deserialize(ValueInput input);
}
