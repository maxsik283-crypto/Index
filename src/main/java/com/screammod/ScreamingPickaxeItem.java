package com.screammod;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * Кирка Крика:
 *  - орёт при каждой добытой руде/блоке
 *  - копает область 3x3 (приседание отключает)
 *  - в руке даёт Спешку III
 *  - ПКМ: оглушительный крик, отбрасывает и бьёт мобов вокруг (кулдаун 10 сек)
 */
public class ScreamingPickaxeItem extends PickaxeItem {
	private static final int COOLDOWN_TICKS = 200;

	public ScreamingPickaxeItem(ToolMaterial material, Item.Settings settings) {
		super(material, settings);
	}

	@Override
	public boolean postMine(ItemStack stack, World world, BlockState state, BlockPos pos, LivingEntity miner) {
		if (!world.isClient && miner instanceof PlayerEntity player) {
			world.playSound(null, pos, SoundEvents.ENTITY_GOAT_SCREAMING_AMBIENT, SoundCategory.PLAYERS,
					0.8f, 0.7f + world.random.nextFloat() * 0.6f);
			if (!player.isSneaking()) {
				breakArea(world, pos, player);
			}
		}
		return super.postMine(stack, world, state, pos, miner);
	}

	private void breakArea(World world, BlockPos center, PlayerEntity player) {
		Direction face;
		float pitch = player.getPitch();
		if (pitch > 55f) {
			face = Direction.DOWN;
		} else if (pitch < -55f) {
			face = Direction.UP;
		} else {
			face = player.getHorizontalFacing();
		}

		for (int a = -1; a <= 1; a++) {
			for (int b = -1; b <= 1; b++) {
				if (a == 0 && b == 0) {
					continue;
				}
				BlockPos target = switch (face.getAxis()) {
					case X -> center.add(0, a, b);
					case Y -> center.add(a, 0, b);
					case Z -> center.add(a, b, 0);
				};
				BlockState targetState = world.getBlockState(target);
				if (targetState.isAir()) {
					continue;
				}
				float hardness = targetState.getHardness(world, target);
				if (hardness < 0 || hardness > 50) {
					continue; // бедрок и подобное не трогаем
				}
				if (targetState.isIn(BlockTags.PICKAXE_MINEABLE) || targetState.isIn(BlockTags.SHOVEL_MINEABLE)) {
					world.breakBlock(target, true, player);
				}
			}
		}
	}

	@Override
	public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
		if (!world.isClient && selected && entity instanceof PlayerEntity player) {
			player.addStatusEffect(new StatusEffectInstance(StatusEffects.HASTE, 40, 2, true, false, true));
		}
		super.inventoryTick(stack, world, entity, slot, selected);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (user.getItemCooldownManager().isCoolingDown(this)) {
			return TypedActionResult.pass(stack);
		}

		if (!world.isClient) {
			world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_GHAST_SCREAM, SoundCategory.PLAYERS, 2.0f, 0.6f);
			world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 1.5f, 1.0f);

			Box area = user.getBoundingBox().expand(8.0);
			List<LivingEntity> targets = world.getEntitiesByClass(LivingEntity.class, area,
					e -> e != user && e.isAlive());
			for (LivingEntity target : targets) {
				Vec3d push = target.getPos().subtract(user.getPos()).normalize().multiply(1.8).add(0, 0.6, 0);
				target.setVelocity(push);
				target.velocityModified = true;
				target.damage(world.getDamageSources().sonicBoom(user), 6.0f);
				target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 100, 1));
			}

			user.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 200, 1));
			stack.damage(5, user, hand == Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		}

		user.getItemCooldownManager().set(this, COOLDOWN_TICKS);
		return TypedActionResult.success(stack, world.isClient());
	}

	@Override
	public void appendTooltip(ItemStack stack, Item.TooltipContext context, List<Text> tooltip, TooltipType type) {
		tooltip.add(Text.translatable("tooltip.screammod.screaming_pickaxe.1"));
		tooltip.add(Text.translatable("tooltip.screammod.screaming_pickaxe.2"));
		tooltip.add(Text.translatable("tooltip.screammod.screaming_pickaxe.3"));
		super.appendTooltip(stack, context, tooltip, type);
	}
}
