package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.Event;

import net.minecraft.world.entity.Entity;

/** Posted when the local player swings at / attacks an entity (client side, informational only). */
public final class AttackEntityEvent extends Event {
    public static final AttackEntityEvent INSTANCE = new AttackEntityEvent();

    private Entity target;

    private AttackEntityEvent() {
    }

    public AttackEntityEvent set(Entity target) {
        this.target = target;
        return this;
    }

    public Entity target() {
        return target;
    }
}
