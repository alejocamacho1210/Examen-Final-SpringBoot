package com.coworkhub.presentation;

import java.util.List;

import com.coworkhub.business.IncidentService;
import com.coworkhub.presentation.ApiDtos.IncidentRequest;
import com.coworkhub.presentation.ApiDtos.IncidentResponse;
import com.coworkhub.presentation.ApiDtos.IncidentSummaryResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "bearerAuth")
public class IncidentController {
    private final IncidentService incidents;

    public IncidentController(IncidentService incidents) {
        this.incidents = incidents;
    }

    @PostMapping("/api/reservas/{id}/incidencia")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MEMBER') and @authz.isBookingOwner(#id, authentication)")
    @Operation(summary = "Reportar incidencia de una reserva propia")
    public IncidentResponse report(@PathVariable Long id, @Valid @RequestBody IncidentRequest request) {
        return incidents.report(id, request.tipo(), request.descripcion());
    }

    @GetMapping("/api/salas/{id}/incidencias")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Listar incidencias de una sala")
    public List<IncidentResponse> listByRoom(@PathVariable Long id) {
        return incidents.listByRoom(id);
    }

    @GetMapping("/api/salas/{id}/incidencias/resumen")
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    @Operation(summary = "Consultar resumen de incidencias de una sala")
    public IncidentSummaryResponse summaryByRoom(@PathVariable Long id) {
        return incidents.summaryByRoom(id);
    }
}
