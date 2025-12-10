package com.mrcrayfish.controllable.mixin.client;

import com.mrcrayfish.controllable.Controllable;
import com.mrcrayfish.controllable.client.Buttons;
import com.mrcrayfish.controllable.client.Controller;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Author: MrCrayfish
 */
@Mixin(GuiContainer.class)
public abstract class ContainerScreenMixin
{
    @Shadow
    private ItemStack shiftClickedSlot;

    /**
     * Modified to allow Quick Move (Shift-Click) via controller
     * using @ModifyArgs to avoid conflicts with other inventory mods.
     */
    @ModifyArgs(method = "mouseClicked", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;handleMouseClick(Lnet/minecraft/inventory/Slot;IILnet/minecraft/inventory/ClickType;)V", ordinal = 1))
    private void modifyOnClickedArgs(Args args)
    {
        // Argument indices: 0 = Slot, 1 = slotId, 2 = mouseButton, 3 = ClickType
        Slot slotIn = args.get(0);
        int slotId = args.get(1);

        if(slotId != -999 && canQuickMove())
        {
            // Replicate the side-effect from the original mod logic
            this.shiftClickedSlot = slotIn != null && slotIn.getHasStack() ? slotIn.getStack().copy() : ItemStack.EMPTY;
            
            // Change the click type to QUICK_MOVE without removing the original method call
            args.set(3, ClickType.QUICK_MOVE);
        }
    }

    @ModifyArgs(method = "mouseReleased", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/inventory/GuiContainer;handleMouseClick(Lnet/minecraft/inventory/Slot;IILnet/minecraft/inventory/ClickType;)V", ordinal = 9))
    private void modifyOnReleasedArgs(Args args)
    {
        Slot slotIn = args.get(0);
        int slotId = args.get(1);

        if(slotId != -999 && canQuickMove())
        {
            this.shiftClickedSlot = slotIn != null && slotIn.getHasStack() ? slotIn.getStack().copy() : ItemStack.EMPTY;
            args.set(3, ClickType.QUICK_MOVE);
        }
    }

    /**
     * Checks if a controller is connected and the quick move button is down
     */
    private static boolean canQuickMove()
    {
        Controller controller = Controllable.getController();
        return controller != null && Controllable.isButtonPressed(Buttons.B);
    }
}
