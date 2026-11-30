package com.coworkhub.business;

import java.util.List;

import com.coworkhub.domain.IncidentType;
import com.coworkhub.presentation.ApiDtos.IncidentResponse;
import com.coworkhub.presentation.ApiDtos.IncidentSummaryResponse;

public interface IncidentService {
    IncidentResponse report(Long bookingId, IncidentType type, String description);
    List<IncidentResponse> listByRoom(Long roomId);
    IncidentSummaryResponse summaryByRoom(Long roomId);
}
