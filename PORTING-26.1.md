# Sophisticated Core: Fabric 26.1.2 port

Unofficial port of Sophisticated Core (P3pp3rF1y) to Fabric on Minecraft 26.1.2. It starts from upstream's NeoForge
`26.1` branch (release 1.5.44, commit `d2da0dc9`) and lives on branch `26.1-fabric`.

Sophisticated Core, Sophisticated Backpacks and Sophisticated Backpacks Create Integration are All Rights Reserved.
The author gave permission for this port to be published on GitHub for a private modpack launcher only. Do not
publish it anywhere else (no Modrinth or CurseForge) and do not share it beyond that.

Port order: Sophisticated Core, then Sophisticated Backpacks (`Documents/git/SophisticatedBackpacks`), then the
Create integration (`Documents/git/SophisticatedBackpacksCreateIntegration`). Core is published to maven local
(`./gradlew publishToMavenLocal`) for the other two.

## Build

- Loom 1.17.20 (non-remapping), Gradle 9.5.1, Java 25, Fabric Loader 0.20.1, Fabric API 0.155.3+26.1.2.
- Config: Forge Config API Port 26.1.5 (keeps `ModConfigSpec` and the same TOML files).
- Team Reborn Energy 5.0.0 (`api` + jar-in-jar) for the energy side of the transfer layer.
- Version: `<upstream>+mc26.1.2-fabric.<port build>` (`upstream_version`, `port_build` in `gradle.properties`).
- Datagen is not run; the committed `src/generated/resources` are used (package `data` is excluded from compile).
- `src/test` (upstream JUnit/Mockito tests against NeoForge types) is kept but not compiled or run
  (`compileTestJava` and `test` are disabled in `build.gradle`).
- Compile only dependencies for the optional mods: JEI 29.47.0.109 (fabric jar, not transitive), REI 26.1.819
  (full jar + api + default plugin, Architectury, basic-math), Create Fly (`create_fly_jar`), Trinkets Updated 4.0.1+26.1,
  Iris, Mouse Tweaks, Item Borders, Open Parties and Claims, Crafting Tweaks, Balm and Trash Slot (Modrinth maven).
  Packages of compats without a Fabric 26.1.2 build are listed in `disabledCompats` in `build.gradle`.
- `./gradlew runServer` boots a dev server (`run/server`, `eula=true`); stop it with `stop` on stdin.

## NeoForge to Fabric

NeoForge-shaped compatibility layer: `net.p3pp3rf1y.sophisticatedcore.port` (based on the one written for the Extra
Utilities Reborn port). Sophisticated Backpacks and the Create integration use it too. Package layout:
`port.transfer` (+ `.fabric` adapters), `port.capabilities`, `port.fluids`, `port.net`, `port.registry`, `port.event`,
`port.menu`, `port.client`, `port.crafting`, `port.component`, `port.extension`, `port.server`, `port.util`.
No NeoForge named default methods are injected into vanilla classes (other mods inject the same signatures).

| NeoForge | Fabric port |
|---|---|
| `@Mod` constructor with `IEventBus`, `Dist`, `ModContainer` | `SophisticatedCore` (`ModInitializer`) and `SophisticatedCoreClient` (`ClientModInitializer`); same order as the constructor |
| `FMLConstructModEvent` (compat init), `FMLCommonSetupEvent` (compat setup) | `CompatRegistry.initCompats()` in `onInitialize`; `setupCompatsOnce()` on `SERVER_STARTING` / `CLIENT_STARTED` so every mod is initialized first |
| `ICompat#init(IEventBus)` | `ICompat#init()` (the bus parameter is gone) |
| `DeferredRegister`, `DeferredHolder` | `port.registry` (eager; registers on `register(...)`); class loading of `ModItems`, `ModFluids`, ... registers, called in the old constructor order |
| Data component fields `Supplier<DataComponentType<T>>` (`ModCoreDataComponents`) | plain `DataComponentType<T>` fields (vanilla `get/set/has` take them directly; NeoForge's `Supplier` overloads would have needed injection). `.get()` calls were removed |
| `DeferredRegister#addAlias` (`render_info_tag` -> `render_data`) | `RegistryAliases` + `MixinMappedRegistry` (`get`, `getValue`, `containsKey`) |
| `ModConfigSpec`, `container.registerConfig`, `ConfigurationScreen`, `ModConfigEvent.Reloading` | same `ModConfigSpec`; `ConfigRegistry`, `ConfigScreenFactoryRegistry` (skipped when `configured` is loaded, as upstream) and `ModConfigEvents.reloading` from Forge Config API Port |
| Access transformer | `sophisticatedcore.accesswidener`. Methods upstream overrides (`AbstractContainerMenu#doClick`, `AbstractContainerScreen#getHoveredSlot`, `#isHovering`, `#recalculateQuickCraftRemaining`) are `extendable` instead of `accessible` (private in vanilla). Entries for 26.1.2 renames (`renderSlotHighlight*`, `renderFloatingItem`, `GuiGraphics#renderTooltipInternal`) were dropped because Core does not use them. New entries: `Screen#renderables`, `leftPos/topPos/hoveredSlot` (replace NeoForge `getGuiLeft/getGuiTop/getSlotUnderMouse`), `ItemContainerContents#items` (replaces `getSlots()`), `RecipeManager#recipes`, `Ingredient#values`, `ExperienceOrb#setValue`, `EquipmentSlot#countLimit`, `AbstractHorse#inventory`, `GuiGraphicsExtractor` internals, `RenderPipelines#register`, `ConditionalItemModelProperties#ID_MAPPER` |
| `net.neoforged.neoforge.transfer.*` | `port.transfer` (own implementation on Fabric transactions, see below) |
| `Capabilities.*`, `BlockCapability<T, C>`, `ItemCapability`, `EntityCapability`, `RegisterCapabilitiesEvent`; `stack/level/entity.getCapability(...)` | `port.capabilities` with the same two type parameters; `cap.getCapability(level, pos, side)`, `cap.getCapability(stack, itemAccess)`, `cap.getCapability(entity, ctx)`, `itemAccess.getCapability(cap)`. Block and item capabilities are bridged to `ItemStorage`, `FluidStorage`, Team Reborn `EnergyStorage`; items of other mods are found through the Fabric item lookups with an `ItemAccess` backed `ContainerItemContext` (`ItemAccessContext`) |
| `FluidStack`, `FluidStackTemplate`, `SimpleFluidContent`, `FluidType.BUCKET_VOLUME` | `port.fluids` (no per fluid default components; `FluidType` only keeps the constant) |
| `FluidType` "experience" (light 10, density 800, viscosity 1500), `BaseFlowingFluid` | `ModFluids.XpFluid` (`FlowingFluid`, same defaults, no block) and `FluidVariantAttributes` (name `fluid_type.sophisticatedcore.experience`, light 10, viscosity 1500). `fluid.getFluidType().getDescriptionId` became `FluidStack#getHoverName`, `isLighterThanAir` goes through `FluidVariantAttributes` |
| `RegisterClientExtensionsEvent` (fluid), `RegisterFluidModelsEvent`, `FluidTintSource` | `FluidRenderingRegistry.register(still, flowing, FluidModel.Unbaked)`; `port.client.fluid.FluidTintSource` (same shape, extends `BlockTintSource`) |
| `neoforge:fluid_container` item model of `xp_bucket` | normal item model with a generated, masked and animated `item/xp_bucket_fluid.png` (the NeoForge mask applied to the XP still texture, alpha 0xD9), same look |
| `RegisterPayloadHandlersEvent`, `PayloadRegistrar`, `IPayloadContext`, `PacketDistributor`, `ClientPacketDistributor` | `port.net.PayloadRegistrar` (`PayloadTypeRegistry` + `ServerPlayNetworking`; clientbound receivers are queued and installed by `SophisticatedCoreClient`), `IPayloadContext`, `PacketDistributor` (`sendToPlayer`, `sendToPlayersNear`), `ClientPacketDistributor` |
| `NeoForgeStreamCodecs.enumCodec` | `port.net.NeoForgeStreamCodecs` |
| `player.openMenu(provider, buf -> ...)`, `IMenuTypeExtension` | `port.menu.PortMenus` (`ExtendedMenuType` / `ExtendedMenuProvider` with a byte buffer) |
| `MenuProvider#shouldTriggerClientSideContainerClosingOnOpen` | `IMenuProviderExtension` + `MixinServerPlayer` (wraps the `closeContainer()` call of `openMenu(MenuProvider)`) |
| `Item#getMaxStackSize(ItemStack)` (`EnderLinkerItem`) | `IMaxStackSizeItem` + `MixinItemStack` (overrides `ItemInstance#getMaxStackSize` in `ItemStack`) |
| `Item#onItemUseFirst` (`EnderLinkerItem`) | `UseBlockCallback` (before the block is used) |
| `Slot#getSlotIndex`, `Slot#isSameInventory`, `Slot#setBackground` | `getContainerSlot`; `IIdentifiedInventorySlot` (slots implement it, callers use `IIdentifiedInventorySlot.isSameInventory(a, b)`); `SlotSuppliedHandler#setBackground` + `getNoItemIcon` |
| `AbstractContainerMenu#doClick` is protected | `doClick` is `extendable` through the access widener; `StorageContainerMenuBase` overrides it as upstream |
| `ItemStack#getBurnTime`, `getXpRepairRatio`, `DyeColor.getColor(stack)`, `getTags` | `FuelValues#burnDuration`, constant 2 (the NeoForge default), `DataComponents.DYE`, `Entity#entityTags` |
| `Ingredient#isSimple`, `ICustomIngredient`, `DataComponentIngredient`, `CompoundIngredient`, `CustomDisplayIngredient` | `!requiresTesting()`; Fabric `CustomIngredient` (`IExactDisplayStacksIngredient`); `port.crafting.PortIngredients` (`fabric:components`, `fabric:any`); `port.crafting.CustomDisplayIngredient` (`sophisticatedcore:custom_display`) |
| `RecipeMatcher` | copy in `port.util` |
| `ICondition`, `neoforge:conditions`, `neoforge:mod_loaded`, `neoforge:or` (recipes, advancements in `src/generated/resources`) | `ResourceCondition` / `ResourceConditionType` `sophisticatedcore:item_enabled`; `fabric:load_conditions`, `fabric:all_mods_loaded`, `fabric:or` (JSON rewritten with a script). Datagen builders attach conditions through `FabricDataGenHelper.addConditions` |
| `OnDatapackSyncEvent#sendRecipes(CRAFTING, STONECUTTING)` | `SYNC_DATA_PACK_CONTENTS` clears caches; the serializers of all crafting and stonecutting recipes are marked with `RecipeSynchronization.synchronizeRecipeSerializer` on `SERVER_STARTED` and `END_DATA_PACK_RELOAD` |
| `RecipesReceivedEvent` | `ClientRecipeSynchronizedEvent` (`RecipeMap.create(recipes)`) |
| `AddServerReloadListenersEvent` | `ResourceLoader.registerReloadListener`; the settings template loader implements `PreparableReloadListener` and reads the registry lookup from the shared state |
| `SavedDataType` without data fixer | `port.util.SavedDataTypes.create` (null data fixer type) |
| `LevelTickEvent.Pre/Post`, `LevelEvent.Load/Unload`, `ServerTickEvent.Post`, `ServerStartedEvent`, `ServerStoppedEvent` | `ServerTickEvents.START_LEVEL_TICK/END_LEVEL_TICK/END_SERVER_TICK`, `ServerLevelEvents.LOAD/UNLOAD`, `ServerLifecycleEvents`; client: `ClientTickEvents`, `ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE` |
| `PlayerEvent.PlayerLoggedIn/Out` | `ServerPlayConnectionEvents.JOIN/DISCONNECT` |
| `PlayerEvent.ItemCraftedEvent` | `PortEvents.ITEM_CRAFTED`, fired by `MixinResultSlot` at the end of `ResultSlot#checkTakeAchievements` |
| `BlockEntity#onLoad`, `#onChunkUnloaded` (`ControllerBlockEntityBase`) | `ServerBlockEntityEvents.BLOCK_ENTITY_LOAD/UNLOAD` (unload also fires when the block entity is removed) |
| `ModList`, `FMLEnvironment.dist`, `SidedThreadGroups.SERVER`, `ServerLifecycleHooks`, `ObfuscationReflectionHelper`, `FakePlayer` | `FabricLoader`, `FabricLoader#getEnvironmentType`, `ServerLifecycleHooks.isServerThread()` (server reference kept from lifecycle events), `port.server.ServerLifecycleHooks`, plain reflection, Fabric `FakePlayer` |
| `Entity#getPersistentData` (magnet flags) | read by reflection when another mod injects it, plus `Entity#entityTags` |
| `Tags.Items.DYES`, `MUSIC_DISCS` | `ConventionalItemTags` (same `c:` ids) |
| `ScreenEvent.KeyPressed.Pre`, `MouseButtonPressed.Pre`, `Render.Post` | `ScreenKeyboardEvents.allowKeyPress`, `ScreenMouseEvents.allowMouseClick`, `ScreenEvents.afterExtract` (registered per screen from `ScreenEvents.BEFORE_INIT`) |
| `ContainerScreenEvent.Render.Foreground` | `ClientPortEvents.CONTAINER_SCREEN_FOREGROUND`, fired by `MixinAbstractContainerScreen` after `extractLabels`; Core's own screens call it themselves, as upstream |
| `ItemTooltipEvent`, `RenderTooltipEvent`, `ClientHooks.gatherTooltipComponents` | `ItemTooltipCallback`; `port.client.ClientHooks` (tooltip layout without the events) |
| `SubmitCustomGeometryEvent` | `LevelRenderEvents.COLLECT_SUBMITS` |
| `RegisterKeyMappingsEvent`, `KeyConflictContext`, `KeyModifier`, `IKeyConflictContext` | `KeyMappingHelper.registerKeyMapping`; `port.client.settings` and `ContextKeyMapping` (context and modifier are only applied by `isActiveAndMatches`; 26.1 vanilla allows several mappings per key) |
| `RegisterParticleProvidersEvent`, `RegisterRenderPipelinesEvent`, `RegisterPictureInPictureRenderersEvent`, `RegisterConditionalItemModelPropertyEvent` | `ParticleProviderRegistry`, `RenderPipelines.register`, `PictureInPictureRendererRegistry`, `ConditionalItemModelProperties.ID_MAPPER.put` |
| `ScrollPanel` | copy in `port.client.gui.widget` |
| `GuiGraphicsExtractor#submitPictureInPictureRenderState`, `#peekScissorStack` | `port.client.GuiGraphicsHelper` |
| `MutableDataComponentHolder` | `port.component.MutableDataComponentHolder` (`of(ItemStack)`); `ComponentItemStacksHandler` has an `ItemStack` constructor |
| `FluidUtil.tryPlaceFluid` | `port.transfer.fluid.FluidUtil` (modelled on `BucketItem#emptyContents`) |
| `LivingEntityEquipmentWrapper` (slot wrappers use `setItemSlot`, which already calls `onEquipItem`), `PlayerInventoryWrapper`, `ResourceHandlerUtil`, `EmptyResourceHandler`, `CombinedResourceHandler`, `EmptyEnergyHandler` | NeoForge 26.1 sources adapted to the port transactions |
| `MixinEntity` (skipped `Entity#syncData` for the fake player) | dropped: Core has no data attachments and Fabric has no such method |
| `MixinResourceHandlerUtil` | folded into `ResourceHandlerUtil#isFull` (`IInsertBlockOverride`) |
| Create mixins (`sophisticatedcore.create.mixins.json`) | `CreateMixinPlugin` applies them only when `create` is loaded; they target Create Fly (`com.zurrtum.create`, same class names) |

### Transfer

The layer mirrors the NeoForge 26.1 transfer API on top of Fabric transactions: `Transaction.openRoot()` is a Fabric outer
transaction, nested ones are Fabric nested transactions, and `SnapshotJournal` is a Fabric `SnapshotParticipant`
(changes become permanent on the outer commit; `onRootCommit` runs once, at that commit, with the original state).
Fluids are mB inside the mod; the adapters convert at the Fabric boundary (81 droplets per mB, whole mB only). Energy is
1 FE = 1 E.

`port.transfer.fabric.ItemHandlerStorage` (a `ResourceHandler<ItemResource>` seen as a Fabric `Storage<ItemVariant>`, for
`ItemStorage.SIDED`) is a `SlottedStorage` with one `SingleSlotStorage` per index, empty slots included, so hoppers,
pipes and Create funnels can insert and extract through it. Every call goes through the wrapped handler's own
`insert` / `extract` (so filters, void, stack and slot limits apply, and the returned amount is what the handler
accepted or gave); nothing is read from a raw item list. The handler's journals register with the caller's Fabric
transaction through `TransactionContext.wrap(...)`, so an aborted or simulated (nested then aborted) transaction leaves
the handler unchanged and contents-changed, save and sync callbacks run once, in the final commit of the outermost
Fabric transaction. A handler that voids items reports them as accepted and deletes them in its commit callback.
`ItemAccess` over a Fabric `ContainerItemContext` (`ContextItemAccess`) and the reverse (`ItemAccessContext`) work the
same way.

## Compat

Compat code is only reached through `CompatRegistry`'s factory lambdas, so a compat class is never loaded when its mod
is absent. The dedicated server was started with none of the optional mods present.

| Upstream compat | Fabric 26.1.2 |
|---|---|
| JEI | ported against JEI 29.47.0.109 (`jei_mod_plugin` entrypoint `CoreJeiPlugin`); fluid ghost ingredients use `FabricTypes.FLUID_STACK`; compiles, not run in game |
| REI | ported against REI 26.1.819+fabric (`rei_client` `CoreReiClientPlugin`, `rei_common` `CoreReiCommonPlugin`). Upstream's REI code was never finished (registration commented out, client plugin used a removed helper), so the client plugin now registers the catalog's display generators for every focused stack. Compiles, not run in game |
| Create | ported against Create Fly (mod id `create`, package `com.zurrtum.create`); mounted storages are Containers there (`ItemInventory`), `MountedStorageBase` implements the Container methods on top of the handler. Mixin `MixinAbstractContraptionEntity` only applies with Create present. Compiles; not run with Create |
| Curios, Accessories | replaced by Trinkets Updated 4.0.1+26.1 (`eu.pb4.trinkets`, mod id `trinkets`): `TrinketsCompat` adds all trinket inventories as player inventory and equipment inventory providers. Upstream's Curios compat was an empty stub (and Accessories was disabled), so this is new behaviour |
| Iris | ported (Iris 1.11.4+26.1-fabric API unchanged); client only |
| Crafting Tweaks | ported against 26.1.2.4+fabric-26.1.2 (+ Balm 26.1.2.15) |
| Trash Slot | ported against 26.1.2.5+fabric-26.1.2 |
| Mouse Tweaks | ported against 26.1-2.31-fabric |
| Item Borders | ported against 1.3.1; the call that upstream had commented out ("readd when ItemBorders ports") is enabled (`ItemBorders.renderBorder(graphics, slot)`) |
| Open Parties and Claims | ported against fabric-26.1.2-0.33.0 |
| Chipped | no Fabric 26.1.2 build (Modrinth lists none); package excluded from compile |
| EMI | no compat code upstream (commented out); no Fabric 26.1.2 build on Modrinth |
| FTB Chunks | no Fabric 26.1.2 build found (not on Modrinth, no public maven checked); package excluded |
| Inventory Sorter | no Fabric 26.1.2 build found (not on Modrinth); package excluded |
| Reliquary | no Fabric 26.1.2 build (Modrinth lists none); package excluded |
| Sawmill | ported against Universal Sawmill 26.1.2-1.9.4 (Fabric, mod id `sawmill`, needs Moonlight; found under the project `universal-sawmill`); `WoodcuttingEntry` no longer carries the recipe, the sorted entries are mapped back by id. The upgrade item and its container are registered by Sophisticated Backpacks. Compiles, boots with Sawmill, GUI not run |

`src/disabledcompats` is untouched.

## Log

- 2026-11-30: branch created, Gradle build replaced with Loom.
- 2026-11-30: `port` layer created from the Extra Utilities Reborn one and extended with what Core needs (generic
  capabilities, `EmptyResourceHandler`, `CombinedResourceHandler`, `FluidStack` mirror of NeoForge's, `FluidStackTemplate`,
  `SimpleFluidContent`, `NeoForgeStreamCodecs`, `PayloadRegistrar`, key mapping and fluid tint helpers, `PortMenus`).
  Access transformer converted to an access widener (field descriptors looked up with javap in the 26.1.2 jar).
  First compile of the unchanged sources: 3,082 errors.
- 2026-11-30: `./gradlew build` succeeds (tests disabled), `./gradlew publishToMavenLocal` works, and
  `./gradlew runServer` boots (`Done`) and stops cleanly with no optional mods. All common mixins
  (`MixinAllay`, `MixinMappedRegistry`, `MixinItemStack`, `MixinResultSlot`, `MixinServerPlayer`) apply (`defaultRequire` 1).
  The Create mixin config loads and applies nothing without Create.
- 2026-11-30: `ItemHandlerStorage` reworked as a `SlottedStorage` (see Transfer) for Sophisticated Backpacks' placed
  backpacks.
- 2026-11-30: branch `26.1-fabric-fixes`: PORT TODOs resolved (see TODO): `LivingEntityEquipmentWrapper` and horse inventories in
  `Capabilities.Item.ENTITY`, magnet persistent data flags and `take`/`onItemPickup`, feeding via `ItemStack#finishUsingItem`.
- 2026-11-30: server-side checks on the dedicated test server (see `port-testing/sophisticated-backpacks.md`) found two bugs, both fixed:
  1. `RecipeHelper.setLevel` picked the cache by the calling thread (`ServerLifecycleHooks.isServerThread`), but the server
     levels load before `SERVER_STARTING` registers the server, so the server level went into the client cache and every
     recipe lookup on a dedicated server (compacting, cooking inputs, crafting and stonecutter recipes, `getPropertySet`)
     found nothing. The cache is now picked by `Level#isClientSide` and the `ServerLevelEvents.LOAD` handler sets the server first.
  2. `ItemAccess.forStack` (`StackItemAccess`) changed a private copy of the stack, not the stack: the cooking inventory and
     the battery slots (item handlers in the upgrade stack, `ItemAccessItemHandler`) lost every change made through the
     handler, so the auto smelting / smoking / blasting upgrades pushed their output into the backpack again and again
     (unlimited items). `StackItemAccess` now changes count and components of the given stack in place with a snapshot
     journal (the item never changes; an emptied stack takes the same item again).
- Not done in this pass: no client was started (screens, key mappings, fluid and particle rendering, the client mixin
  `MixinAbstractContainerScreen` and `MixinParrot` are unverified at runtime), no game test with JEI, REI, Create or
  the other optional mods installed.

## TODO

- [ ] Run a client and test: storage screen, settings screen, upgrade tabs, key bindings (sort, transfer to storage and
  inventory), xp bucket model and fluid texture, tank fluid rendering, jukebox note particles, block highlights,
  item display preview, stash tooltips, config screen.
- [ ] Test with JEI, REI, Create Fly, Trinkets, Crafting Tweaks, Trash Slot, Mouse Tweaks, Item Borders and Iris installed.
- [ ] Verify the 26.1.2 recipe sync (`synchronizeRecipeSerializer` for crafting and stonecutting recipe serializers) with a
  client that has Core.
- No Fabric equivalent and nothing on Fabric uses it (left as plain notes in the code): `CommonHooks.setCraftingPlayer`
  (crafting upgrade), `RenderTooltipEvent.GatherComponents` (`GuiHelper`, `ClientHooks`), `IClientItemExtensions` custom
  tooltip fonts (`LargeResultSelector`, `BlockConverterRecipeControl`).
- Events NeoForge fires that other Fabric mods reach through the vanilla method instead (Core calls the same vanilla
  methods): `ItemTossEvent` (`Player#drop`), `PlayerEvent.ItemSmeltedEvent` (cooking result slot, upstream already does
  vanilla's `onCraftedBy` and `awardUsedRecipesAndPopExperience`), `LivingEntityUseItemEvent.Finish` (feeding upgrade calls
  `ItemStack#finishUsingItem`), `ItemEntityPickupEvent.Post` (magnet calls `Player#take`, `awardStat`, `onItemPickup` as
  `ItemEntity#playerTouch`), `ItemStackedOnOtherEvent` (`overrideStackedOnOther` / `overrideOtherStackedOnMe`).
- The magnet upgrade reads `PreventRemoteMovement` and `AllowMachineMovement` from entity tags and from
  `Entity#getPersistentData()` when another mod injects it (checked 2026-11-30: AE2: Fabricated only adds it to block entities, and no mod in the pack adds it to entities, so in practice the entity tags are what count); found once by reflection, absent is fine.
- `Capabilities.Item.ENTITY` follows NeoForge `CapabilityHooks`: players, `Container` entities (chest boats, chest and hopper
  minecarts), `AbstractHorse` inventories, and hands plus armor equipment of any other `LivingEntity`. Villagers now get
  equipment like on NeoForge (previously their inventory). `ENTITY_AUTOMATION` is not ported (Core does not use it).
- `PortIngredients.dataComponent(strict, stack)` always uses `fabric:components` (no exact match mode); only the recipe viewer
  display builders use it.
- `FluidStack` has no per fluid default components (Fabric fluids have none).
- Public API changes Sophisticated Backpacks has to follow: `ICompat#init()` has no bus parameter; `CompatInfo` takes a
  Fabric `VersionPredicate`; `ModCoreDataComponents` fields are `DataComponentType`s (no `.get()`); `Slot#getSlotIndex` ->
  `getContainerSlot`, `isSameInventory` through `IIdentifiedInventorySlot`; `ItemContainerContents#getSlots()` ->
  `items.size()`; `MutableDataComponentHolder.of(stack)`; menus with extra data open through `PortMenus`.
- Datagen (`data` package) does not compile on Fabric and is not run; if it is needed later it must be ported to
  `FabricDataGenerator` (the recipe builders in `crafting` already compile against vanilla `RecipeOutput`).
- `src/test` needs a Fabric test setup (JUnit and Mockito plus the port layer instead of NeoForge types).
- REI compat is the least certain part (upstream was unfinished); see the table.

## Changes made while porting Sophisticated Backpacks

- `port.registry.DeferredRegister`: `createEntities` / `registerEntityType`, `getEntries`.
- `FluidUtil.interactWithFluidHandler`, `FluidUtil.triggerSoundAndGameEvent`; `ItemResource#is(TagKey)` and `#test(Predicate)`.
- `ContextKeyMapping#consumeContextClick`: vanilla counts the clicks of a mapping regardless of its context and modifier.
- `CompatRegistry.initCompats()` can be called by every mod that registers compats; compats that were initialized are skipped.
- `sophisticatedcore.mixins.json` did not list `MixinResultSlot` (item crafted event) and the client `MixinAbstractContainerScreen`
  (container screen foreground event); both are listed now.
- `DeferredServerTasks`: Fabric fires `BLOCK_ENTITY_LOAD` while the chunk is loading, so the controller `onLoad` (it asks for
  other blocks) runs at the end of the tick; `onChunkUnloaded` is called from `ServerChunkEvents.CHUNK_UNLOAD` because
  `BLOCK_ENTITY_UNLOAD` also fires for removed block entities.
- The Sawmill compat package is enabled (see the compat table).
