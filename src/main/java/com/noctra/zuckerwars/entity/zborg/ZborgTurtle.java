package com.noctra.zuckerwars.entity.zborg;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** update7: Zuckerborg Turtle (generated; behaviour from the vanilla class, faction rules in simulation/ZborgFaction). */
public class ZborgTurtle extends net.minecraft.world.entity.animal.Turtle implements ZborgMob {
    public ZborgTurtle(EntityType<? extends net.minecraft.world.entity.animal.Turtle> type, Level level) { super(type, level); }
}
