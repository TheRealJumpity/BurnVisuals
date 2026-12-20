package com.burnvisuals.core.event;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import com.burnvisuals.BurnVisualsMod;

/**
 * Minimal reflection-based event bus. Listener tables are stored in
 * copy-on-write arrays so {@link #post(Event)} never allocates and is safe to
 * call while listeners are being (un)registered.
 */
public final class EventBus {
    private static final EventBus INSTANCE = new EventBus();

    public static EventBus get() {
        return INSTANCE;
    }

    private static final class Listener {
        final Object owner;
        final Method method;
        final int priority;

        Listener(Object owner, Method method, int priority) {
            this.owner = owner;
            this.method = method;
            this.priority = priority;
        }
    }

    private final Map<Class<?>, CopyOnWriteArrayList<Listener>> listeners = new ConcurrentHashMap<>();

    private EventBus() {
    }

    /** Registers every {@link EventTarget} method on the given object. */
    public void register(Object owner) {
        for (Class<?> type = owner.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Method method : type.getDeclaredMethods()) {
                EventTarget target = method.getAnnotation(EventTarget.class);
                if (target == null) {
                    continue;
                }
                if (method.getParameterCount() != 1 || !Event.class.isAssignableFrom(method.getParameterTypes()[0])) {
                    BurnVisualsMod.LOGGER.warn("Ignoring invalid @EventTarget method {}#{}", type.getName(), method.getName());
                    continue;
                }
                if (Modifier.isStatic(method.getModifiers())) {
                    BurnVisualsMod.LOGGER.warn("Ignoring static @EventTarget method {}#{}", type.getName(), method.getName());
                    continue;
                }
                method.setAccessible(true);
                Class<?> eventType = method.getParameterTypes()[0];
                CopyOnWriteArrayList<Listener> list = listeners.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList<>());
                // Avoid double registration of the same owner/method pair.
                boolean exists = false;
                for (Listener existing : list) {
                    if (existing.owner == owner && existing.method.equals(method)) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    list.add(new Listener(owner, method, target.priority()));
                    List<Listener> sorted = new ArrayList<>(list);
                    sorted.sort(Comparator.comparingInt((Listener l) -> l.priority).reversed());
                    list.clear();
                    list.addAll(sorted);
                }
            }
        }
    }

    /** Removes every listener that was registered for the given object. */
    public void unregister(Object owner) {
        for (CopyOnWriteArrayList<Listener> list : listeners.values()) {
            list.removeIf(l -> l.owner == owner);
        }
    }

    /**
     * Dispatches an event to all listeners registered for its exact class.
     * Cancellation is honoured: once a {@link CancellableEvent} is cancelled,
     * lower priority listeners are skipped.
     */
    public <T extends Event> T post(T event) {
        CopyOnWriteArrayList<Listener> list = listeners.get(event.getClass());
        if (list == null || list.isEmpty()) {
            return event;
        }
        boolean cancellable = event instanceof CancellableEvent;
        for (Listener listener : list) {
            if (cancellable && ((CancellableEvent) event).isCancelled()) {
                break;
            }
            try {
                listener.method.invoke(listener.owner, event);
            } catch (InvocationTargetException e) {
                BurnVisualsMod.LOGGER.error("Listener {}#{} threw while handling {}",
                        listener.owner.getClass().getName(), listener.method.getName(),
                        event.getClass().getSimpleName(), e.getCause());
            } catch (IllegalAccessException e) {
                BurnVisualsMod.LOGGER.error("Listener {}#{} is not accessible",
                        listener.owner.getClass().getName(), listener.method.getName(), e);
            }
        }
        return event;
    }
}
