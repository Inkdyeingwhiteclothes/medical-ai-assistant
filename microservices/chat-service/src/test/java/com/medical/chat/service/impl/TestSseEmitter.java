package com.medical.chat.service.impl;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

class TestSseEmitter extends SseEmitter {

    private final List<Object> events = new ArrayList<>();
    private boolean completed;

    @Override
    public synchronized void send(Object object) throws IOException {
        events.add(object);
    }

    @Override
    public synchronized void send(SseEventBuilder builder) throws IOException {
        events.add(builder);
    }

    @Override
    public synchronized void complete() {
        completed = true;
        super.complete();
    }

    List<Object> getEvents() {
        return events;
    }

    boolean isCompleted() {
        return completed;
    }
}
