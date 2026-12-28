package com.example.booking.repository;

import com.example.booking.domain.Event;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EventMapper {

    Event selectById(@Param("id") long id);

    List<Event> selectPage(@Param("offset") int offset, @Param("limit") int limit);

    long countAll();

    /**
     * Guarda atómica de aforo: sólo incrementa si aún hay plazas.
     * @return filas afectadas (0 = evento completo).
     */
    int incrementReservedCount(@Param("id") long id);

    /** Decrementa el contador con guarda {@code reserved_count > 0}. */
    int decrementReservedCount(@Param("id") long id);
}