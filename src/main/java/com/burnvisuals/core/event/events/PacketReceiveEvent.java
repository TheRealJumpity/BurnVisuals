package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.Event;

import net.minecraft.network.protocol.Packet;

/**
 * Posted when a clientbound packet arrives. Read-only: BurnVisuals never
 * modifies, cancels or sends packets (anti-cheat safe). It is used for
 * things like TPS estimation from time-update packets.
 */
public final class PacketReceiveEvent extends Event {
    public static final PacketReceiveEvent INSTANCE = new PacketReceiveEvent();

    private Packet<?> packet;

    private PacketReceiveEvent() {
    }

    public PacketReceiveEvent set(Packet<?> packet) {
        this.packet = packet;
        return this;
    }

    public Packet<?> packet() {
        return packet;
    }
}
