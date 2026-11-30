package net.p3pp3rf1y.sophisticatedcore.port.menu;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Replaces IMenuTypeExtension.create and the ServerPlayer openMenu overloads that write extra data. */
public final class PortMenus {
   private PortMenus() {
   }

   /** Menu constructors in this mod take (id, inventory, extra data buffer). */
   @FunctionalInterface
   public interface BufferFactory<T extends AbstractContainerMenu> {
      T create(int id, Inventory inventory, FriendlyByteBuf extraData);
   }

   private static final StreamCodec<RegistryFriendlyByteBuf, FriendlyByteBuf> EXTRA_DATA_CODEC = new StreamCodec<>() {
      @Override
      public FriendlyByteBuf decode(RegistryFriendlyByteBuf buf) {
         int length = buf.readVarInt();
         byte[] bytes = new byte[length];
         buf.readBytes(bytes);
         return new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
      }

      @Override
      public void encode(RegistryFriendlyByteBuf buf, FriendlyByteBuf data) {
         ByteBuf copy = data.copy();
         buf.writeVarInt(copy.readableBytes());
         buf.writeBytes(copy);
      }
   };

   public static <T extends AbstractContainerMenu> MenuType<T> create(BufferFactory<T> factory) {
      return new ExtendedMenuType<T, FriendlyByteBuf>(factory::create, EXTRA_DATA_CODEC);
   }

   private static final class Provider implements ExtendedMenuProvider<FriendlyByteBuf>, net.p3pp3rf1y.sophisticatedcore.port.extension.IMenuProviderExtension {
      private final MenuProvider delegate;
      private final Consumer<FriendlyByteBuf> writer;

      private Provider(MenuProvider delegate, Consumer<FriendlyByteBuf> writer) {
         this.delegate = delegate;
         this.writer = writer;
      }

      @Override
      public FriendlyByteBuf getScreenOpeningData(ServerPlayer player) {
         FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
         this.writer.accept(buf);
         return buf;
      }

      @Override
      public boolean shouldTriggerClientSideContainerClosingOnOpen() {
         return !(this.delegate instanceof net.p3pp3rf1y.sophisticatedcore.port.extension.IMenuProviderExtension extension) || extension.shouldTriggerClientSideContainerClosingOnOpen();
      }

      @Override
      public Component getDisplayName() {
         return this.delegate.getDisplayName();
      }

      @Override
      public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
         return this.delegate.createMenu(id, inventory, player);
      }
   }

   public static java.util.OptionalInt openMenu(ServerPlayer player, MenuProvider provider, Consumer<FriendlyByteBuf> extraData) {
      return player.openMenu(new Provider(provider, extraData));
   }

   public static java.util.OptionalInt openMenu(ServerPlayer player, MenuProvider provider, BlockPos pos) {
      return openMenu(player, provider, buf -> buf.writeBlockPos(pos));
   }
}
