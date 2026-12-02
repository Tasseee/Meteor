package dev.nightfall.mixin;

import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Freecam no longer cancels the real player's tick. The player must continue
 * moving and processing normal input while only the render camera is detached.
 */
@Mixin(class_746.class)
public abstract class FreecamPlayerMovementMixin {
}
