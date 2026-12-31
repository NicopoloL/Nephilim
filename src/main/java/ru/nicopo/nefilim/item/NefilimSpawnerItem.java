package ru.nicopo.nefilim.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import ru.nicopo.nefilim.entity.NefilimEntity;
import ru.nicopo.nefilim.registry.ModEntities;

public class NefilimSpawnerItem extends Item {
    public NefilimSpawnerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        NefilimEntity robot = ModEntities.NEFILIM.get().create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (robot == null) {
            return InteractionResult.FAIL;
        }

        robot.moveTo(
                pos.getX() + 0.5,
                pos.getY(),
                pos.getZ() + 0.5,
                context.getPlayer() == null ? 0 : context.getPlayer().getYRot(),
                0
        );

        level.addFreshEntity(robot);
        if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
            context.getItemInHand().shrink(1);
        }

        return InteractionResult.CONSUME;
    }
}
