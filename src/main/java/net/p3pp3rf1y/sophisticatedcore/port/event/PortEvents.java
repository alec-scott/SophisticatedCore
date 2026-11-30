package net.p3pp3rf1y.sophisticatedcore.port.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Events NeoForge has but Fabric API does not; fired from the mixins in the port.mixin package. */
public final class PortEvents {
   private PortEvents() {
   }

   @FunctionalInterface
   public interface PlayerTick {
      void onTick(Player player);
   }

   @FunctionalInterface
   public interface LivingJump {
      void onJump(LivingEntity entity);
   }

   @FunctionalInterface
   public interface ItemCrafted {
      void onCrafted(Player player, ItemStack crafting, Container craftMatrix);
   }

   @FunctionalInterface
   public interface ItemToss {
      void onToss(Player player, ItemEntity itemEntity);
   }

   @FunctionalInterface
   public interface ContainerOpen {
      void onOpen(Player player, AbstractContainerMenu menu);
   }

   /** End of Player.tick on both logical sides. */
   public static final Event<PlayerTick> PLAYER_TICK_POST = EventFactory.createArrayBacked(PlayerTick.class, listeners -> player -> {
      for (PlayerTick listener : listeners) {
         listener.onTick(player);
      }
   });
   public static final Event<LivingJump> LIVING_JUMP = EventFactory.createArrayBacked(LivingJump.class, listeners -> entity -> {
      for (LivingJump listener : listeners) {
         listener.onJump(entity);
      }
   });
   public static final Event<ItemToss> ITEM_TOSS = EventFactory.createArrayBacked(ItemToss.class, listeners -> (player, itemEntity) -> {
      for (ItemToss listener : listeners) {
         listener.onToss(player, itemEntity);
      }
   });
   /** A menu was opened for a server player. */
   public static final Event<ContainerOpen> CONTAINER_OPEN = EventFactory.createArrayBacked(ContainerOpen.class, listeners -> (player, menu) -> {
      for (ContainerOpen listener : listeners) {
         listener.onOpen(player, menu);
      }
   });

   /** NeoForge PlayerEvent.ItemCraftedEvent: end of ResultSlot.checkTakeAchievements. */
   public static final Event<ItemCrafted> ITEM_CRAFTED = EventFactory.createArrayBacked(ItemCrafted.class, listeners -> (player, crafting, craftMatrix) -> {
      for (ItemCrafted listener : listeners) {
         listener.onCrafted(player, crafting, craftMatrix);
      }
   });
}
