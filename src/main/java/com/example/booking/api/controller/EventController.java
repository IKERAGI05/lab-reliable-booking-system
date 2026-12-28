package com.example.booking.api.controller;

import com.example.booking.api.dto.EventResponse;
import com.example.booking.api.dto.PageResponse;
import com.example.booking.service.EventService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Catálogo público de eventos. */
@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public PageResponse<EventResponse> list(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return eventService.list(page, size);
    }

    @GetMapping("/{id}")
    public EventResponse get(@PathVariable long id) {
        return eventService.get(id);
    }
}
