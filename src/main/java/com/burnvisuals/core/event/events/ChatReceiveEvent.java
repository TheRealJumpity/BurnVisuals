package com.burnvisuals.core.event.events;

import com.burnvisuals.core.event.CancellableEvent;

import net.minecraft.network.chat.Component;

/** Posted when a chat/system message is about to be displayed. Listeners may replace the text. */
public final class ChatReceiveEvent extends CancellableEvent {
    public static final ChatReceiveEvent INSTANCE = new ChatReceiveEvent();

    private Component message;

    private ChatReceiveEvent() {
    }

    public ChatReceiveEvent set(Component message) {
        reset();
        this.message = message;
        return this;
    }

    public Component message() {
        return message;
    }

    public void setMessage(Component message) {
        this.message = message;
    }
}
