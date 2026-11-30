package com.coworkhub.business;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.coworkhub.domain.Booking;
import com.coworkhub.domain.BookingStatus;
import com.coworkhub.domain.Incident;
import com.coworkhub.domain.IncidentType;
import com.coworkhub.persistence.BookingRepository;
import com.coworkhub.persistence.IncidentRepository;
import com.coworkhub.persistence.RoomRepository;
import com.coworkhub.presentation.ApiDtos.IncidentResponse;
import com.coworkhub.presentation.ApiDtos.IncidentSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class IncidentServiceImpl implements IncidentService {
    private final BookingRepository bookings;
    private final IncidentRepository incidents;
    private final RoomRepository rooms;
    private final Clock clock;

    public IncidentServiceImpl(BookingRepository bookings, IncidentRepository incidents, RoomRepository rooms, Clock clock) {
        this.bookings = bookings;
        this.incidents = incidents;
        this.rooms = rooms;
        this.clock = clock;
    }

    @Override
    public IncidentResponse report(Long bookingId, IncidentType type, String description) {
        Booking booking = bookings.findDetailedByIdForUpdate(bookingId)
            .orElseThrow(() -> Errors.notFound("Reserva"));
        if (booking.getStatus() != BookingStatus.CONFIRMED && booking.getStatus() != BookingStatus.COMPLETED)
            throw Errors.conflict("Solo se pueden reportar incidencias en reservas confirmadas o completadas", "EX-01");
        if (incidents.existsByBookingId(bookingId))
            throw Errors.conflict("La reserva ya tiene una incidencia", "EX-02");

        Incident incident = new Incident();
        incident.setBooking(booking);
        incident.setType(type);
        incident.setDescription(description);
        incident.setCreatedAt(LocalDateTime.now(clock));
        return map(incidents.saveAndFlush(incident));
    }

    @Override
    @Transactional(readOnly = true)
    public List<IncidentResponse> listByRoom(Long roomId) {
        requireRoom(roomId);
        return incidents.findAllByBookingRoomIdOrderByCreatedAtDescIdDesc(roomId).stream()
            .map(this::map)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public IncidentSummaryResponse summaryByRoom(Long roomId) {
        requireRoom(roomId);
        Map<IncidentType, Long> byType = new LinkedHashMap<>();
        incidents.countByTypeForRoom(roomId).forEach(count -> byType.put(count.getType(), count.getTotal()));
        long total = byType.values().stream().mapToLong(Long::longValue).sum();
        return new IncidentSummaryResponse(roomId, total, byType);
    }

    private void requireRoom(Long roomId) {
        if (!rooms.existsById(roomId)) throw Errors.notFound("Sala");
    }

    private IncidentResponse map(Incident incident) {
        return new IncidentResponse(incident.getId(), incident.getBooking().getId(), incident.getType(),
            incident.getDescription(), incident.getCreatedAt());
    }
}
