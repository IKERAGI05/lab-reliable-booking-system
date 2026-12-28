package com.example.booking.service;

import com.example.booking.api.dto.EventResponse;
import com.example.booking.api.dto.PageResponse;
import com.example.booking.api.exception.ApiException;
import com.example.booking.domain.Event;
import com.example.booking.repository.EventMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Consulta de eventos (solo lectura). */
@Service
public class EventService {

    private static final int MAX_PAGE_SIZE = 100;

    private final EventMapper eventMapper;

    public EventService(EventMapper eventMapper) {
        this.eventMapper = eventMapper;
    }

    @Transactional(readOnly = true)
    public PageResponse<EventResponse> list(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        List<Event> events = eventMapper.selectPage(safePage * safeSize, safeSize);
        long total = eventMapper.countAll();
        return PageResponse.of(events.stream().map(EventResponse::from).toList(),
                safePage, safeSize, total);
    }

    @Transactional(readOnly = true)
    public EventResponse get(long id) {
        Event event = eventMapper.selectById(id);
        if (event == null) {
            throw ApiException.eventNotFound(id);
        }
        return EventResponse.from(event);
    }
}
