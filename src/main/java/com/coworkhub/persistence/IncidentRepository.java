package com.coworkhub.persistence;

import java.util.List;

import com.coworkhub.domain.Incident;
import com.coworkhub.domain.IncidentType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IncidentRepository extends JpaRepository<Incident, Long> {
    boolean existsByBookingId(Long bookingId);

    @EntityGraph(attributePaths = "booking")
    List<Incident> findAllByBookingRoomIdOrderByCreatedAtDescIdDesc(Long roomId);

    @Query("""
        select i.type as type, count(i) as total
        from Incident i
        where i.booking.room.id = :roomId
        group by i.type
        """)
    List<IncidentTypeCount> countByTypeForRoom(@Param("roomId") Long roomId);

    interface IncidentTypeCount {
        IncidentType getType();
        long getTotal();
    }
}
