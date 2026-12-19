package com.woxayz.apothicpenchanting.mixin;

import com.woxayz.apothicpenchanting.network.ApothicPenchantNetworking;
import com.woxayz.apothicpenchanting.network.StatsPayload;
import com.woxayz.apothicpenchanting.table.GuiLayout;
import com.woxayz.apothicpenchanting.table.StoredBooks;
import com.woxayz.apothicpenchanting.table.SyncedTableStats;
import com.woxayz.apothicpenchanting.table.TableMenuHooks;
import com.woxayz.apothicpenchanting.table.TablePower;
import com.woxayz.apothicpenchanting.table.TableStats;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Set;

import dev.shadowsoffire.apotheosis.ench.table.EnchantingRecipe;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;

import archives.tater.penchant.menu.PenchantmentMenu;
import archives.tater.penchant.registry.PenchantFlag;

@Mixin(value = PenchantmentMenu.class, remap = false)
public abstract class PenchantmentMenuMixin implements TableMenuHooks {
    @Shadow private ContainerLevelAccess access;
    @Shadow private Player player;
    @Shadow private DataSlot bookCount;
    @Shadow private Container enchantSlots;
    @Shadow private List<Enchantment> displayedEnchantments;
    @Shadow private Runnable onSlotsChange;
    @Shadow private boolean dropOnClose;

    @Unique private TableStats apothicpenchanting$stats = TableStats.EMPTY;
    @Unique private boolean apothicpenchanting$booksLoaded;
    @Unique private boolean apothicpenchanting$closing;

    @ModifyConstant(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;Lnet/minecraft/world/Container;ZZ)V",
            constant = @Constant(intValue = 95)
    )
    private int apothicpenchanting$shiftInventory(int original) {
        return original + GuiLayout.EXTRA;
    }

    @ModifyConstant(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;Lnet/minecraft/world/Container;ZZ)V",
            constant = @Constant(intValue = 63)
    )
    private int apothicpenchanting$shiftSlots(int original) {
        return original + GuiLayout.HEADER;
    }

    /** 1.20.1 places the hotbar at a fixed 153. The inventory rows move with 95, the hotbar does not. */
    @ModifyConstant(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;Lnet/minecraft/world/Container;ZZ)V",
            constant = @Constant(intValue = 153)
    )
    private int apothicpenchanting$shiftHotbar(int original) {
        return original + GuiLayout.EXTRA;
    }

    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;Lnet/minecraft/world/Container;Z)V",
            at = @At("RETURN")
    )
    private void apothicpenchanting$booksOnOpen(int containerId, Inventory inventory, ContainerLevelAccess access, Container slots, boolean dropOnClose, CallbackInfo ci) {
        if (player.level().isClientSide || !PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        // Easy Magic keeps the slots in the block. Those items are not copied into the table capability.
        if (!dropOnClose) {
            this.access.execute((level, pos) -> bookCount.set(TablePower.compute(player, level, pos, ItemStack.EMPTY).books()));
            return;
        }
        apothicpenchanting$booksLoaded = true;
        this.access.execute((level, pos) -> {
            if (level.getBlockEntity(pos) instanceof EnchantmentTableBlockEntity table && this.enchantSlots.getItem(1).isEmpty()) {
                ItemStack stored = StoredBooks.get(table);
                if (!stored.isEmpty()) this.enchantSlots.setItem(1, stored);
            }
            bookCount.set(TablePower.compute(player, level, pos, ItemStack.EMPTY).books());
        });
    }

    @Inject(method = "sendEnchantments", at = @At("RETURN"))
    private void apothicpenchanting$sendWithEnchantments(CallbackInfo ci) {
        apothicpenchanting$publish();
    }

    /** Penchant recounts vanilla books here, including the unlock refresh in stillValid. Put the Eterna count back. */
    @Inject(method = "refreshTableState", at = @At("RETURN"), remap = false)
    private void apothicpenchanting$keepBookCount(boolean sendPacket, CallbackInfo ci) {
        if (player.level().isClientSide || !PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        PenchantmentMenu menu = (PenchantmentMenu) (Object) this;
        this.access.execute((level, pos) -> {
            apothicpenchanting$stats = TablePower.compute(player, level, pos, menu.getEnchantingStack());
            bookCount.set(apothicpenchanting$stats.books());
        });
    }

    @Inject(method = "slotsChanged", at = @At("HEAD"), remap = true)
    private void apothicpenchanting$statsBeforeList(Container container, CallbackInfo ci) {
        if (player.level().isClientSide || !PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        if (apothicpenchanting$booksLoaded) apothicpenchanting$saveBooks();
        apothicpenchanting$publish();
    }

    @Inject(method = "slotsChanged", at = @At(value = "INVOKE", target = "Ljava/lang/Runnable;run()V"), remap = true)
    private void apothicpenchanting$beforeList(Container container, CallbackInfo ci) {
        if (!PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        apothicpenchanting$filter(apothicpenchanting$current());
    }

    @Inject(method = "removed", at = @At("HEAD"), remap = true)
    private void apothicpenchanting$clear(Player player, CallbackInfo ci) {
        if (player.level().isClientSide) SyncedTableStats.clear();
    }

    @Inject(method = "lambda$removed$10", at = @At("HEAD"), remap = false)
    private void apothicpenchanting$keepBooks(Player player, Level level, BlockPos pos, CallbackInfo ci) {
        if (level.isClientSide || !PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        apothicpenchanting$closing = true;
        boolean kept = false;
        if (level.getBlockState(pos).getBlock() instanceof EnchantmentTableBlock && level.getBlockEntity(pos) instanceof EnchantmentTableBlockEntity table) {
            StoredBooks.set(table, enchantSlots.getItem(1));
            kept = true;
        }
        if (kept || !(level.getBlockState(pos).getBlock() instanceof EnchantmentTableBlock)) {
            enchantSlots.setItem(1, ItemStack.EMPTY);
        }
    }

    @Inject(method = "stillValid", at = @At("RETURN"), cancellable = true, remap = true)
    private void apothicpenchanting$anyTable(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !dropOnClose) return;
        cir.setReturnValue(access.evaluate(
                (level, pos) -> level.getBlockState(pos).getBlock() instanceof EnchantmentTableBlock
                        && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0,
                true));
    }

    @Inject(method = "isAvailable", at = @At("RETURN"), cancellable = true)
    private void apothicpenchanting$treasureKnown(Enchantment enchantment, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) return;
        if (apothicpenchanting$current().grants(enchantment, ((PenchantmentMenu) (Object) this).getEnchantingStack())) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "handleEnchant", at = @At("HEAD"), cancellable = true)
    private void apothicpenchanting$rejectHidden(Enchantment enchantment, CallbackInfo ci) {
        PenchantmentMenu menu = (PenchantmentMenu) (Object) this;
        if (!PenchantFlag.REWORKED_TABLE_MENU.isEnabled() || menu.isDisenchanting() || !menu.isEnchanting()) return;
        TableStats stats = apothicpenchanting$current();
        if (stats.ready() && !stats.allows(enchantment, menu.getEnchantingStack())) ci.cancel();
    }

    @Redirect(method = "isAvailable", at = @At(value = "INVOKE", target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z"))
    private boolean apothicpenchanting$availableTreasure(Set<?> set, Object enchantment) {
        return apothicpenchanting$countTreasure(set, enchantment);
    }

    @Redirect(method = "rebuildDisplayed", at = @At(value = "INVOKE", target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z"))
    private boolean apothicpenchanting$listedTreasure(Set<?> set, Object enchantment) {
        return apothicpenchanting$countTreasure(set, enchantment);
    }

    @Unique
    private boolean apothicpenchanting$countTreasure(Set<?> set, Object enchantment) {
        if (set.contains(enchantment)) return true;
        if (!(enchantment instanceof Enchantment ench)) return false;
        return apothicpenchanting$current().grants(ench, ((PenchantmentMenu) (Object) this).getEnchantingStack());
    }

    @Override
    public void apothicpenchanting$onClientStats() {
        ((PenchantmentMenu) (Object) this).slotsChanged(enchantSlots);
    }

    @Override
    public void apothicpenchanting$infuse() {
        if (player.level().isClientSide || !PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        PenchantmentMenu menu = (PenchantmentMenu) (Object) this;
        if (!menu.isEnchanting() || menu.isDisenchanting()) return;
        access.execute((level, pos) -> {
            ItemStack stack = menu.getEnchantingStack();
            TableStats stats = TablePower.compute(player, level, pos, stack);
            EnchantingRecipe match = EnchantingRecipe.findMatch(level, stack, stats.eterna(), stats.quanta(), stats.arcana());
            if (match == null || stack.isEmpty()) return;
            int cost = Math.max(1, (int) Math.ceil(match.getRequirements().eterna()));
            ItemStack lapis = menu.getIngredientStack();
            if (!player.isCreative() && (lapis.isEmpty() || player.experienceLevel < cost)) return;
            ItemStack result = match.assemble(stack, stats.eterna(), stats.quanta(), stats.arcana());
            if (result.isEmpty()) return;
            if (!player.isCreative()) {
                player.onEnchantmentPerformed(stack, cost);
                lapis.shrink(1);
            }
            menu.getSlot(0).set(result);
            player.awardStat(Stats.ENCHANT_ITEM);
            if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, result, cost);
            level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, level.random.nextFloat() * 0.1F + 0.9F);
        });
    }

    @Override
    public void apothicpenchanting$republish() {
        apothicpenchanting$publish();
    }

    @Unique
    private void apothicpenchanting$saveBooks() {
        if (apothicpenchanting$closing) return;
        access.execute((level, pos) -> {
            if (level.getBlockEntity(pos) instanceof EnchantmentTableBlockEntity table) {
                StoredBooks.set(table, enchantSlots.getItem(1));
            }
        });
    }

    @Unique
    private void apothicpenchanting$publish() {
        if (player.level().isClientSide || !(player instanceof ServerPlayer serverPlayer)) return;
        if (!PenchantFlag.REWORKED_TABLE_MENU.isEnabled()) return;
        access.execute((level, pos) -> {
            PenchantmentMenu menu = (PenchantmentMenu) (Object) this;
            apothicpenchanting$stats = TablePower.compute(player, level, pos, menu.getEnchantingStack());
            bookCount.set(apothicpenchanting$stats.books());
            ApothicPenchantNetworking.sendToPlayer(serverPlayer, new StatsPayload(apothicpenchanting$stats));
        });
    }

    @Unique
    private TableStats apothicpenchanting$current() {
        if (player.level().isClientSide) return SyncedTableStats.get();
        if (!apothicpenchanting$stats.ready()) {
            access.execute((level, pos) -> apothicpenchanting$stats = TablePower.compute(player, level, pos, ((PenchantmentMenu) (Object) this).getEnchantingStack()));
        }
        return apothicpenchanting$stats;
    }

    @Unique
    private void apothicpenchanting$filter(TableStats stats) {
        PenchantmentMenu menu = (PenchantmentMenu) (Object) this;
        if (!menu.isEnchanting() || menu.isDisenchanting() || !stats.ready()) return;
        ItemStack stack = menu.getEnchantingStack();
        displayedEnchantments = displayedEnchantments.stream().filter(enchantment -> stats.allows(enchantment, stack)).toList();
    }
}
