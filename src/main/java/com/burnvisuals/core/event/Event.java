package com.burnvisuals.core.event;

/**
 * Base type for every BurnVisuals event. Event instances are meant to be
 * cached and reused by the code that posts them so no garbage is created
 * on hot render/tick paths.
 */
public abstract class Event {
}
