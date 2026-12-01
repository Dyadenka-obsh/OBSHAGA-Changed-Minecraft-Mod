package net.ltxprogrammer.changed.block.entity;

import com.google.common.collect.ImmutableList;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.ltxprogrammer.changed.ability.IAbstractChangedEntity;
import net.ltxprogrammer.changed.block.StasisChamber;
import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.entity.ModifiableEntity;
import net.ltxprogrammer.changed.entity.ModificationVector;
import net.ltxprogrammer.changed.entity.SeatEntity;
import net.ltxprogrammer.changed.entity.TransfurCause;
import net.ltxprogrammer.changed.entity.ai.ImmediateTransfurDecision;
import net.ltxprogrammer.changed.entity.animation.AnimationEvent;
import net.ltxprogrammer.changed.entity.animation.StasisAnimationParameters;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.init.ChangedAnimationEvents;
import net.ltxprogrammer.changed.init.ChangedBlockEntities;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.init.ChangedItems;
import net.ltxprogrammer.changed.init.ChangedSounds;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.init.ChangedTransfurVariants;
import net.ltxprogrammer.changed.item.FluidCanister;
import net.ltxprogrammer.changed.item.Syringe;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.ltxprogrammer.changed.util.EntityUtil;
import net.ltxprogrammer.changed.world.inventory.StasisChamberMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.WaterFluid;
import net.minecraft.world.phys.AABB;

import org.jetbrains.annotations.NotNull;

public class StasisChamberBlockEntity extends BaseContainerBlockEntity implements SeatableBlockEntity, StackedContentsCompatible {
   private SeatEntity entityHolder;
   private float fluidLevel = 0.0F;
   private float fluidLevelO = 0.0F;
   private final List<StasisChamberBlockEntity.ScheduledCommand> scheduledCommands = new ArrayList<>();
   @Nullable
   private StasisChamberBlockEntity.ScheduledCommand currentCommand = null;
   private LivingEntity cachedEntity;
   private final ContainerOpenersCounter openersCounter = new ContainerOpenersCounter() {
      protected void onOpen(Level level, BlockPos blockPos, BlockState blockState) {
      }

      protected void onClose(Level level, BlockPos blockPos, BlockState blockState) {
      }

      protected void openerCountChanged(Level level, BlockPos blockPos, BlockState blockState, int p_155364_, int count) {
      }

      protected boolean isOwnContainer(Player player) {
         if (!(player.containerMenu instanceof StasisChamberMenu)) {
            return false;
         } else if (player.containerMenu instanceof StasisChamberMenu stasisMenu) {
            return stasisMenu.blockEntity == StasisChamberBlockEntity.this;
         } else {
            if (((StasisChamberMenu)player.containerMenu).container instanceof CompoundContainer compoundContainer) {
               compoundContainer.contains(StasisChamberBlockEntity.this);
            }

            return false;
         }
      }
   };
   public NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
   private int waitDuration = 0;
   private boolean stabilized = false;
   private boolean skipModify = false;
   private boolean onetimeMenuOpen = true;
   protected final ContainerData dataAccess = new ContainerData() {
      public int get(int dataSlot) {
         return switch (dataSlot) {
            case 0 -> (int)(StasisChamberBlockEntity.this.fluidLevel * 1000.0F);
            default -> 0;
         };
      }

      public void set(int dataSlot, int dataValue) {
         switch (dataSlot) {
            case 0:
               StasisChamberBlockEntity.this.fluidLevel = (float)dataValue * 0.001F;
         }
      }

      public int getCount() {
         return 1;
      }
   };

   @NotNull
   protected Component getDefaultName() {
      return Component.translatable("container.changed.stasis_chamber");
   }

   @NotNull
   protected AbstractContainerMenu createMenu(int id, @NotNull Inventory inventory) {
      return new StasisChamberMenu(id, inventory, this, this.dataAccess);
   }

   public StasisChamberBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ChangedBlockEntities.STASIS_CHAMBER.get(), pos, state);
   }

   public boolean isEmpty() {
      for (ItemStack itemstack : this.items) {
         if (!itemstack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public void startOpen(Player player) {
      if (!this.remove && !player.isSpectator()) {
         this.openersCounter.incrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public void stopOpen(Player player) {
      if (!this.remove && !player.isSpectator()) {
         this.openersCounter.decrementOpeners(player, this.getLevel(), this.getBlockPos(), this.getBlockState());
      }
   }

   public ItemStack getItem(int p_58328_) {
      return (ItemStack)this.items.get(p_58328_);
   }

   public ItemStack removeItem(int p_58330_, int p_58331_) {
      return ContainerHelper.removeItem(this.items, p_58330_, p_58331_);
   }

   public ItemStack removeItemNoUpdate(int p_58387_) {
      return ContainerHelper.takeItem(this.items, p_58387_);
   }

   @Override
   protected NonNullList<ItemStack> getItems() {
      return this.items;
   }

   @Override
   protected void setItems(NonNullList<ItemStack> items) {
      this.items = items;
   }

   public void setItem(int slotId, ItemStack stack) {
      ItemStack existingItem = (ItemStack)this.items.get(slotId);
      boolean flag = !stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, existingItem);
      this.items.set(slotId, stack);
      if (stack.getCount() > this.getMaxStackSize()) {
         stack.setCount(this.getMaxStackSize());
      }

      if (slotId == 0 && !flag) {
         this.setChanged();
      }

      if (slotId == 1 && !flag) {
         this.setChanged();
      }
   }

   public int getContainerSize() {
      return this.items.size();
   }

   public boolean stillValid(Player player) {
      return this.level.getBlockEntity(this.worldPosition) != this
         ? false
         : player.distanceToSqr((double)this.worldPosition.getX() + 0.5, (double)this.worldPosition.getY() + 0.5, (double)this.worldPosition.getZ() + 0.5) <= 64.0;
   }

   public boolean canPlaceItem(int slotId, ItemStack stack) {
      if (slotId == 0) {
         return stack.is((Item)ChangedItems.LATEX_SYRINGE.get());
      } else {
         return slotId == 1 ? stack.is((Item)ChangedItems.LATEX_SYRINGE.get()) : false;
      }
   }

   public void clearContent() {
      this.items.clear();
   }

   public void fillStackedContents(StackedContents contents) {
      for (ItemStack itemstack : this.items) {
         contents.accountStack(itemstack);
      }
   }

   @Override
   protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.saveAdditional(tag, registries);
      tag.putFloat("fluidLevel", this.fluidLevel);
      tag.putFloat("fluidLevelO", this.fluidLevelO);
      ContainerHelper.saveAllItems(tag, this.items, registries);
      tag.putInt("waitDuration", this.waitDuration);
      tag.putBoolean("stabilized", this.stabilized);
      if (this.entityHolder != null) {
         tag.putInt("entityHolderId", this.entityHolder.getId());
      }

      ListTag commandTag = new ListTag();
      this.scheduledCommands.stream().map(command -> StringTag.valueOf(command.name())).forEach(commandTag::add);
      tag.put("scheduledCommands", commandTag);
      if (this.currentCommand != null) {
         tag.putString("currentCommand", this.currentCommand.name());
      }
   }

   @Override
   protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
      super.loadAdditional(tag, registries);
      this.fluidLevel = tag.getFloat("fluidLevel");
      this.fluidLevelO = tag.getFloat("fluidLevelO");
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(tag, this.items, registries);
      this.waitDuration = tag.getInt("waitDuration");
      this.stabilized = tag.getBoolean("stabilized");
      if (tag.contains("entityHolderId")
         && this.level != null
         && this.level.isClientSide
         && this.level.getEntity(tag.getInt("entityHolderId")) instanceof SeatEntity seat) {
         this.entityHolder = seat;
      }

      this.scheduledCommands.clear();
      ListTag commandTag = tag.getList("scheduledCommands", 8);

      for (int idx = 0; idx < commandTag.size(); idx++) {
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.valueOf(commandTag.getString(idx)));
      }

      this.currentCommand = null;
      if (tag.contains("currentCommand")) {
         this.currentCommand = StasisChamberBlockEntity.ScheduledCommand.valueOf(tag.getString("currentCommand"));
      }
   }

   private void markUpdated() {
      this.setChanged();
      this.getLevel().sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
   }

   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   @Override
   public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   @Override
   public SeatEntity getEntityHolder() {
      return this.entityHolder;
   }

   @Override
   public void setEntityHolder(SeatEntity entityHolder) {
      this.entityHolder = entityHolder;
   }

   public boolean chamberEntity(LivingEntity entity) {
      if (this.entityHolder == null || this.entityHolder.isRemoved()) {
         this.entityHolder = SeatEntity.createFor(entity.level(), this.getBlockState(), this.getBlockPos(), false, false, false);
         this.markUpdated();
      }

      if (this.getSeatedEntity() != null) {
         return false;
      } else if (this.entityHolder != null) {
         if (!this.level.isClientSide && this.getFluidType().orElse(null) instanceof WaterFluid) {
            entity.startRiding(this.entityHolder);
            ChangedAnimationEvents.broadcastEntityAnimation(
               entity, (AnimationEvent<StasisAnimationParameters>)ChangedAnimationEvents.STASIS_IDLE.get(), StasisAnimationParameters.INSTANCE
            );
         }

         return true;
      } else {
         return false;
      }
   }

   public Optional<LivingEntity> getChamberedEntity() {
      if (this.entityHolder == null) {
         return Optional.empty();
      } else {
         return this.getBlockState().getValue(StasisChamber.OPEN)
            ? Optional.empty()
            : Optional.ofNullable(this.entityHolder.getFirstPassenger()).map(entity -> entity instanceof LivingEntity ? (LivingEntity)entity : null);
      }
   }

   public Optional<IAbstractChangedEntity> getChamberedLatex() {
      return this.getChamberedEntity().map(IAbstractChangedEntity::forEither);
   }

   public Optional<StasisChamberBlockEntity.ScheduledCommand> getCurrentCommand() {
      return Optional.ofNullable(this.currentCommand);
   }

   @Nullable
   private TransfurVariant<?> findVariantFromSlots() {
      return this.getSyringe().is((Item)ChangedItems.LATEX_SYRINGE.get()) ? Syringe.getVariant(this.getSyringe()) : null;
   }

   private ItemStack getSyringe() {
      return (ItemStack)this.items.get(0);
   }

   public Optional<TransfurVariant<?>> getConfiguredTransfurVariant() {
      return Optional.ofNullable(this.findVariantFromSlots());
   }

   public ImmutableList<StasisChamberBlockEntity.ScheduledCommand> getScheduledCommands() {
      return ImmutableList.copyOf(this.scheduledCommands);
   }

   public float getFluidLevel() {
      return this.fluidLevel;
   }

   public float getFluidYHeight() {
      return this.getFluidLevel() * 2.75F + 0.125F + (float)this.getBlockPos().below().getY();
   }

   public float getFluidLevel(float partialTick) {
      return Mth.lerp(partialTick, this.fluidLevelO, this.fluidLevel);
   }

   public Optional<Fluid> getFluidType() {
      ItemStack canisterStack = (ItemStack)this.items.get(1);
      return canisterStack.getCount() > 0 && canisterStack.getItem() instanceof FluidCanister canisterItem
         ? Optional.ofNullable(canisterItem.getFluid())
         : Optional.empty();
   }

   public void setFluidLevel(float fluidLevel) {
      this.fluidLevelO = fluidLevel;
      this.fluidLevel = fluidLevel;
   }

   public boolean shouldChamberIdle(LivingEntity entity) {
      return this.openersCounter.getOpenerCount() > 0;
   }

   public static void serverTick(Level level, BlockPos blockPos, BlockState blockState, StasisChamberBlockEntity blockEntity) {
      blockEntity.openersCounter.recheckOpeners(level, blockPos, blockState);
      List<StasisChamberBlockEntity.ScheduledCommand> commands = blockEntity.scheduledCommands;
      if (commands.isEmpty() && !blockEntity.getEntitiesWithin().isEmpty()) {
         commands.add(StasisChamberBlockEntity.ScheduledCommand.DRAIN);
         commands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
         commands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
      }

      if (!commands.isEmpty() && blockEntity.currentCommand == null) {
         blockEntity.currentCommand = commands.get(0);
         commands.remove(0);
         if (blockEntity.currentCommand == null || !blockEntity.currentCommand.canStart(blockEntity)) {
            blockEntity.currentCommand = null;
            blockEntity.markUpdated();
            return;
         }

         blockEntity.markUpdated();
      }

      if (blockEntity.currentCommand != null && !blockEntity.currentCommand.tick(blockEntity)) {
         blockEntity.currentCommand = null;
         blockEntity.markUpdated();
      }
   }

   public boolean isOpen() {
      return (Boolean)this.getBlockState().getValue(StasisChamber.OPEN);
   }

   public boolean isClosed() {
      return !this.isOpen();
   }

   public boolean isFilled() {
      return this.fluidLevel >= 1.0F;
   }

   public boolean isPartiallyFilled() {
      return this.fluidLevel > 0.0F;
   }

   public boolean isClosedAndDrained() {
      return this.isClosed() && this.isDrained();
   }

   public boolean isClosedAndNotFullAndHasFluid() {
      return this.isClosed() && !this.isFilled() && this.getFluidType().isPresent();
   }

   public boolean isDrained() {
      return this.fluidLevel <= 0.0F;
   }

   public boolean isFilledAndHasNoEntity() {
      return this.isFilled() && this.getChamberedEntity().isEmpty();
   }

   public boolean isFilledAndHasEntity() {
      return this.isFilled() && this.getChamberedEntity().isPresent();
   }

   public boolean isFilledAndHasLatex() {
      return this.isFilled() && this.getChamberedLatex().isPresent();
   }

   public <T extends Entity> List<T> getEntitiesWithin(Class<T> clazz) {
      if (!(this.getBlockState().getBlock() instanceof StasisChamber chamber)) {
         return List.of();
      } else {
         AABB var9 = chamber.getDetectionSize(this.getBlockState(), this.level, this.getBlockPos());
         Level level = this.getLevel();
         if (level == null) {
            return List.of();
         } else {
            List<T> entities = level.getEntitiesOfClass(clazz, var9);
            Iterator<T> iterator = entities.iterator();

            while (iterator.hasNext()) {
               T entity = (T)iterator.next();
               AABB entityBox = entity.getBoundingBox();
               if (!var9.contains(entityBox.minX, entityBox.minY, entityBox.minZ)
                  || !var9.contains(entityBox.maxX, entityBox.maxY, entityBox.maxZ)) {
                  iterator.remove();
               }
            }

            return entities;
         }
      }
   }

   public List<LivingEntity> getEntitiesWithin() {
      return this.getEntitiesWithin(LivingEntity.class);
   }

   public List<Player> getPlayersWithin() {
      return this.getEntitiesWithin(Player.class).stream().filter(entity -> entity instanceof Player).map(entity -> (Player)entity).toList();
   }

   public boolean ensureCapturedIsStillInside() {
      List<LivingEntity> entities = this.getEntitiesWithin();
      if (this.cachedEntity == null) {
         this.cachedEntity = entities.stream().findAny().orElse(null);
      }

      if (this.cachedEntity != null) {
         if (this.cachedEntity.isDeadOrDying()) {
            return false;
         }

         if (!entities.contains(this.cachedEntity)) {
            return false;
         }

         this.chamberEntity(this.cachedEntity);
      }

      return this.cachedEntity != null;
   }

   public boolean isPlayerAllowedToConfigure(@Nullable Player controller) {
      if (controller == null) {
         return true;
      } else {
         List<Player> players = this.getPlayersWithin();
         return players.isEmpty() ? true : players.contains(controller);
      }
   }

   public void applyModifications(CompoundTag modifications) {
      if (this.currentCommand == StasisChamberBlockEntity.ScheduledCommand.MODIFY_ENTITY) {
         this.getChamberedLatex().ifPresent(entity -> {
            this.skipModify = true;
            if (entity.getChangedEntity() instanceof ModifiableEntity modifiable) {
               Map<String, ModificationVector> vectors = modifiable.getModificationVectors();
               AtomicBoolean anyMatch = new AtomicBoolean(false);
               modifications.getAllKeys().forEach(key -> {
                  if (vectors.containsKey(key)) {
                     if (vectors.get(key).readFromTag(modifications.get(key))) {
                        anyMatch.set(true);
                     }
                  }
               });
               if (anyMatch.getAcquire()) {
                  ChangedSounds.broadcastSound(entity.getEntity(), ChangedSounds.STASIS_CHAMBER_MODIFY_LATEX, 1.0F, 1.0F);
               }
            } else {
               ChangedTransfurVariants.Gendered.getOpposite(entity.getSelfVariant()).ifPresent(otherVariant -> {
                  entity.replaceVariant((TransfurVariant<?>)otherVariant);
                  ChangedSounds.broadcastSound(entity.getEntity(), ChangedSounds.STASIS_CHAMBER_MODIFY_LATEX, 1.0F, 1.0F);
               });
            }
         });
         this.markUpdated();
      }
   }

   public int getWaitDuration() {
      return this.waitDuration;
   }

   public void setWaitDuration(int waitDuration, @Nullable ServerPlayer controller) {
      waitDuration = Mth.clamp(waitDuration, 0, 2400);
      if (waitDuration <= this.waitDuration || this.isPlayerAllowedToConfigure(controller)) {
         this.waitDuration = waitDuration;
         this.markUpdated();
      }
   }

   public boolean isStabilized() {
      return this.stabilized;
   }

   public void trimSchedule() {
      if (this.currentCommand != null) {
         this.currentCommand = switch (this.currentCommand) {
            case CLOSE_WHEN_EMPTY, RELEASE, DRAIN, WAIT -> null;
            default -> this.currentCommand;
         };
      }

      while (!this.scheduledCommands.isEmpty()) {
         StasisChamberBlockEntity.ScheduledCommand lastCommand = this.scheduledCommands.get(this.scheduledCommands.size() - 1);
         switch (lastCommand) {
            case CLOSE_WHEN_EMPTY:
            case RELEASE:
            case DRAIN:
            case WAIT:
               this.scheduledCommands.remove(this.scheduledCommands.size() - 1);
               break;
            default:
               return;
         }
      }
   }

   public void inputProgram(String program, @Nullable ServerPlayer controller) {
      if ("transfur".equals(program) && !this.scheduledCommands.contains(StasisChamberBlockEntity.ScheduledCommand.TRANSFUR_ENTITY)) {
         this.trimSchedule();
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.OPEN);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CAPTURE_ENTITY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.FILL);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.TRANSFUR_ENTITY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.DRAIN);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
         this.markUpdated();
      } else if ("modify".equals(program) && !this.scheduledCommands.contains(StasisChamberBlockEntity.ScheduledCommand.MODIFY_ENTITY)) {
         this.trimSchedule();
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.OPEN);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CAPTURE_ENTITY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.FILL);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.MODIFY_ENTITY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.DRAIN);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
         this.markUpdated();
      } else if ("captureNextEntity".equals(program) && !this.scheduledCommands.contains(StasisChamberBlockEntity.ScheduledCommand.CAPTURE_ENTITY)) {
         this.trimSchedule();
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.OPEN);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CAPTURE_ENTITY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.WAIT);
         if (this.waitDuration < 200 && this.isPlayerAllowedToConfigure(controller)) {
            this.waitDuration = 200;
         }

         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.DRAIN);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
         this.markUpdated();
      } else if ("toggleStasis".equals(program)) {
         if (!this.stabilized
            && !this.scheduledCommands.contains(StasisChamberBlockEntity.ScheduledCommand.STABILIZE_ENTITY)
            && this.currentCommand != StasisChamberBlockEntity.ScheduledCommand.STABILIZE_ENTITY) {
            this.trimSchedule();
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.OPEN);
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CAPTURE_ENTITY);
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.FILL);
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.STABILIZE_ENTITY);
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.WAIT);
            if (this.waitDuration < 400 && this.isPlayerAllowedToConfigure(controller)) {
               this.waitDuration = 400;
            }

            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.DRAIN);
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
            this.markUpdated();
         } else {
            this.trimSchedule();
            this.currentCommand = StasisChamberBlockEntity.ScheduledCommand.WAKE_ENTITY;
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.WAIT);
            if (this.waitDuration < 400 && this.isPlayerAllowedToConfigure(controller)) {
               this.waitDuration = 400;
            }

            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.DRAIN);
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
            this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
            this.markUpdated();
            this.markUpdated();
         }
      } else if ("createEntity".equals(program) && !this.scheduledCommands.contains(StasisChamberBlockEntity.ScheduledCommand.CREATE_ENTITY)) {
         this.trimSchedule();
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.FILL);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CREATE_ENTITY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.STABILIZE_ENTITY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.WAIT);
         if (this.waitDuration < 600 && this.isPlayerAllowedToConfigure(controller)) {
            this.waitDuration = 600;
         }

         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.DRAIN);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
         this.markUpdated();
      } else if ("discardEntity".equals(program) && !this.scheduledCommands.contains(StasisChamberBlockEntity.ScheduledCommand.DISCARD_ENTITY)) {
         this.trimSchedule();
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.DISCARD_ENTITY);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.DRAIN);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
         this.markUpdated();
      } else if ("abort".equals(program) && !this.scheduledCommands.contains(StasisChamberBlockEntity.ScheduledCommand.DISCARD_ENTITY)) {
         this.currentCommand = StasisChamberBlockEntity.ScheduledCommand.DRAIN;
         this.scheduledCommands.clear();
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.RELEASE);
         this.scheduledCommands.add(StasisChamberBlockEntity.ScheduledCommand.CLOSE_WHEN_EMPTY);
         this.markUpdated();
      }
   }

   public static enum ScheduledCommand {
      OPEN("open", StasisChamberBlockEntity::isClosedAndDrained, blockEntity -> {
         if (blockEntity.getBlockState().getBlock() instanceof StasisChamber chamber) {
            chamber.openDoor(blockEntity.getBlockState(), blockEntity.getLevel(), blockEntity.getBlockPos());
         }

         return false;
      }),
      CAPTURE_ENTITY("capture_entity", StasisChamberBlockEntity::isOpen, blockEntity -> {
         List<LivingEntity> entities = blockEntity.getEntitiesWithin();
         if (entities.size() != 1) {
            return true;
         } else {
            blockEntity.cachedEntity = entities.get(0);
            if (blockEntity.getBlockState().getBlock() instanceof StasisChamber chamber) {
               chamber.closeDoor(blockEntity.getBlockState(), blockEntity.getLevel(), blockEntity.getBlockPos());
            }

            return false;
         }
      }),
      CLOSE("close", StasisChamberBlockEntity::isOpen, blockEntity -> {
         if (blockEntity.getBlockState().getBlock() instanceof StasisChamber chamber) {
            chamber.closeDoor(blockEntity.getBlockState(), blockEntity.getLevel(), blockEntity.getBlockPos());
         }

         return false;
      }),
      FILL("fill", StasisChamberBlockEntity::isClosedAndNotFullAndHasFluid, blockEntity -> {
         if (blockEntity.getBlockState().getBlock() instanceof StasisChamber chamber) {
            chamber.markAsActive(blockEntity.getBlockState(), blockEntity.getLevel(), blockEntity.getBlockPos());
         }

         blockEntity.fluidLevelO = blockEntity.fluidLevel;
         blockEntity.fluidLevel += 0.004166667F;
         if (blockEntity.fluidLevel > 0.6F) {
            blockEntity.ensureCapturedIsStillInside();
         }

         if (blockEntity.isFilled()) {
            blockEntity.fluidLevelO = 1.0F;
            blockEntity.fluidLevel = 1.0F;
         }

         blockEntity.markUpdated();
         return !blockEntity.isFilled();
      }),
      STABILIZE_ENTITY("stabilize_entity", StasisChamberBlockEntity::isFilledAndHasEntity, blockEntity -> {
         if (!blockEntity.ensureCapturedIsStillInside()) {
            return false;
         } else {
            blockEntity.stabilized = true;
            blockEntity.getChamberedEntity().map(EntityUtil::playerOrNull).<Level>map(Entity::level).ifPresent(level -> {
               if (level instanceof ServerLevel serverLevel) {
                  serverLevel.updateSleepingPlayerList();
               }
            });
            return false;
         }
      }),
      WAKE_ENTITY("wake_entity", blockEntity -> blockEntity.isFilledAndHasEntity() && blockEntity.stabilized, blockEntity -> {
         if (!blockEntity.ensureCapturedIsStillInside()) {
            return false;
         } else {
            blockEntity.stabilized = false;
            blockEntity.getChamberedEntity().map(EntityUtil::playerOrNull).<Level>map(Entity::level).ifPresent(level -> {
               if (level instanceof ServerLevel serverLevel) {
                  serverLevel.updateSleepingPlayerList();
               }
            });
            return false;
         }
      }),
      MODIFY_ENTITY(
         "modify_entity",
         StasisChamberBlockEntity::isFilledAndHasLatex,
         blockEntity -> {
            if (!blockEntity.ensureCapturedIsStillInside()) {
               return false;
            } else if (blockEntity.getChamberedEntity().map(blockEntity::shouldChamberIdle).orElse(false)) {
               blockEntity.onetimeMenuOpen = false;
               return true;
            } else {
               if (blockEntity.onetimeMenuOpen && blockEntity.openersCounter.getOpenerCount() <= 0) {
                  blockEntity.onetimeMenuOpen = false;
                  boolean playerOpened = blockEntity.getChamberedEntity().map(entity -> {
                     if (entity instanceof ServerPlayer serverPlayer) {
                        serverPlayer.openMenu(blockEntity.getBlockState().getMenuProvider(blockEntity.level, blockEntity.worldPosition), extra -> {
                           extra.writeBlockPos(blockEntity.worldPosition);
                           extra.writeBoolean(true);
                        });
                        return true;
                     } else {
                        return false;
                     }
                  }).orElse(false);
                  if (playerOpened) {
                     return true;
                  }
               }

               if (blockEntity.skipModify) {
                  blockEntity.skipModify = false;
                  blockEntity.onetimeMenuOpen = true;
                  return false;
               } else {
                  blockEntity.getChamberedLatex()
                     .ifPresent(entity -> ChangedTransfurVariants.Gendered.getOpposite(entity.getSelfVariant()).ifPresent(otherVariant -> {
                           entity.replaceVariant((TransfurVariant<?>)otherVariant);
                           ChangedSounds.broadcastSound(entity.getEntity(), ChangedSounds.STASIS_CHAMBER_MODIFY_LATEX, 1.0F, 1.0F);
                        }));
                  blockEntity.onetimeMenuOpen = true;
                  return false;
               }
            }
         }
      ),
      TRANSFUR_ENTITY(
         "transfur_entity",
         blockEntity -> blockEntity.findVariantFromSlots() != null && blockEntity.isFilledAndHasEntity() && !blockEntity.isFilledAndHasLatex(),
         blockEntity -> {
            if (!blockEntity.ensureCapturedIsStillInside()) {
               return false;
            } else {
               blockEntity.getChamberedEntity()
                  .ifPresent(
                     entity -> {
                        if (TransfurVariant.getEntityVariant(entity) == null) {
                           if (entity.getType().is(ChangedTags.EntityTypes.HUMANOIDS)) {
                              ProcessTransfur.transfur(
                                 entity, ImmediateTransfurDecision.safe(blockEntity.findVariantFromSlots(), TransfurCause.STASIS_CHAMBER, newEntity -> {
                                    blockEntity.cachedEntity = newEntity.getEntity();
                                    blockEntity.ensureCapturedIsStillInside();
                                 })
                              );
                              blockEntity.setItem(0, new ItemStack((ItemLike)ChangedItems.SYRINGE.get()));
                           }
                        }
                     }
                  );
               return blockEntity.getChamberedLatex()
                  .map(IAbstractChangedEntity::getTransfurVariantInstance)
                  .map(TransfurVariantInstance::isTransfurring)
                  .orElse(false);
            }
         }
      ),
      CREATE_ENTITY(
         "create_entity",
         StasisChamberBlockEntity::isFilledAndHasNoEntity,
         blockEntity -> {
            ChangedEntity newEntity = (ChangedEntity)((EntityType)ChangedEntities.CUSTOM_LATEX.get()).create(blockEntity.level);
            newEntity.finalizeSpawn(
               (ServerLevelAccessor)blockEntity.level, blockEntity.level.getCurrentDifficultyAt(newEntity.blockPosition()), MobSpawnType.MOB_SUMMONED, null
            );
            BlockPos blockPos = blockEntity.getBlockPos();
            Direction facing = (Direction)blockEntity.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
            newEntity.moveTo((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ(), facing.toYRot(), 0.0F);
            blockEntity.level.addFreshEntity(newEntity);
            blockEntity.chamberEntity(newEntity);
            ChangedSounds.broadcastSound(newEntity, ChangedSounds.STASIS_CHAMBER_CREATE_LATEX, 1.0F, 1.0F);
            return false;
         }
      ),
      DISCARD_ENTITY("discard_entity", StasisChamberBlockEntity::isFilledAndHasLatex, blockEntity -> {
         LivingEntity entity = blockEntity.getChamberedEntity().orElse(null);
         if (entity != null && !(entity instanceof Player)) {
            ChangedSounds.broadcastSound(entity, ChangedSounds.STASIS_CHAMBER_DISCARD_LATEX, 1.0F, 1.0F);
            entity.stopRiding();
            entity.discard();
            return false;
         } else {
            return false;
         }
      }),
      DRAIN("drain", StasisChamberBlockEntity::isPartiallyFilled, blockEntity -> {
         blockEntity.fluidLevelO = blockEntity.fluidLevel;
         blockEntity.fluidLevel -= 0.00625F;
         if (blockEntity.stabilized) {
            blockEntity.stabilized = false;
            blockEntity.getChamberedEntity().map(EntityUtil::playerOrNull).<Level>map(Entity::level).ifPresent(level -> {
               if (level instanceof ServerLevel serverLevel) {
                  serverLevel.updateSleepingPlayerList();
               }
            });
         }

         if (blockEntity.fluidLevel > 0.6F) {
            blockEntity.ensureCapturedIsStillInside();
         } else {
            SeatEntity seatEntity = blockEntity.getEntityHolder();
            if (seatEntity != null) {
               seatEntity.getPassengers().forEach(Entity::stopRiding);
            }
         }

         if (blockEntity.isDrained()) {
            blockEntity.fluidLevelO = 0.0F;
            blockEntity.fluidLevel = 0.0F;
         }

         blockEntity.markUpdated();
         return !blockEntity.isDrained();
      }),
      RELEASE("release", StasisChamberBlockEntity::isClosedAndDrained, blockEntity -> {
         if (blockEntity.getEntitiesWithin().isEmpty()) {
            return false;
         } else {
            if (blockEntity.getBlockState().getBlock() instanceof StasisChamber chamber) {
               chamber.openDoor(blockEntity.getBlockState(), blockEntity.getLevel(), blockEntity.getBlockPos());
               chamber.markAsInactive(blockEntity.getBlockState(), blockEntity.getLevel(), blockEntity.getBlockPos());
            }

            return false;
         }
      }),
      CLOSE_WHEN_EMPTY("close_when_empty", StasisChamberBlockEntity::isOpen, blockEntity -> {
         if (!blockEntity.getEntitiesWithin().isEmpty()) {
            return true;
         } else {
            if (blockEntity.getBlockState().getBlock() instanceof StasisChamber chamber) {
               chamber.closeDoor(blockEntity.getBlockState(), blockEntity.getLevel(), blockEntity.getBlockPos());
            }

            return false;
         }
      }),
      WAIT("wait", blockEntity -> true, blockEntity -> {
         blockEntity.waitDuration--;
         blockEntity.markUpdated();
         return blockEntity.waitDuration > 0;
      });

      private final String serialName;
      private final Predicate<StasisChamberBlockEntity> predicateCanStart;
      private final Function<StasisChamberBlockEntity, Boolean> functionTick;

      private ScheduledCommand(
         String serialName, Predicate<StasisChamberBlockEntity> predicateCanStart, Function<StasisChamberBlockEntity, Boolean> functionTick
      ) {
         this.serialName = serialName;
         this.predicateCanStart = predicateCanStart;
         this.functionTick = functionTick;
      }

      public boolean canStart(StasisChamberBlockEntity blockEntity) {
         return this.predicateCanStart.test(blockEntity);
      }

      public boolean tick(StasisChamberBlockEntity blockEntity) {
         return this.functionTick.apply(blockEntity);
      }

      public Component getDisplayText() {
         return Component.translatable("changed.stasis.command." + this.serialName);
      }

      public Component getActiveDisplayText() {
         return Component.translatable("changed.stasis.command._active", new Object[]{this.getDisplayText()});
      }
   }
}
