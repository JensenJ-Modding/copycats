package com.copycatsplus.copycats.utility;

import com.simibubi.create.AllBlocks;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Helpers for spawning block particles that use the copycat's material instead of the copycat block itself.
 * <p>
 * Spawning particles with the copycat block state makes the particle engine look up the copycat's own model, which
 * only knows its texture when model data from a loaded block entity is available. When it is not (for example on
 * moving contraptions, or before the block entity has synced), the result is the missing texture.
 */
@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class CopycatParticleUtils {

    /**
     * Return a block state that is safe to use for block particles. Falls back to the copycat base when the material is
     * missing, air, or otherwise has no visible model.
     */
    public static BlockState getParticleMaterial(@Nullable BlockState material) {
        if (material == null || material.isAir() || material.getRenderShape() == RenderShape.INVISIBLE)
            return AllBlocks.COPYCAT_BASE.getDefaultState();
        return material;
    }

    /**
     * Spawn sprint particles using the given material. This replicates the vanilla behaviour in
     * {@code Entity#spawnSprintParticle}, but with the material state instead of the copycat state.
     * <p>
     * Like vanilla, this only has a visible effect on the client; calling it on the server is harmless.
     */
    public static void spawnRunningParticles(Level level, BlockPos pos, Entity entity, BlockState material) {
        BlockState particleState = getParticleMaterial(material);
        Vec3 motion = entity.getDeltaMovement();
        BlockPos entityPos = entity.blockPosition();
        double x = entity.getX() + (level.random.nextDouble() - 0.5D) * (double) entity.getBbWidth();
        double z = entity.getZ() + (level.random.nextDouble() - 0.5D) * (double) entity.getBbWidth();
        if (entityPos.getX() != pos.getX())
            x = Mth.clamp(x, pos.getX(), pos.getX() + 1.0D);
        if (entityPos.getZ() != pos.getZ())
            z = Mth.clamp(z, pos.getZ(), pos.getZ() + 1.0D);
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, particleState),
                x, entity.getY() + 0.1D, z, motion.x * -4.0D, 1.5D, motion.z * -4.0D);
    }
}
