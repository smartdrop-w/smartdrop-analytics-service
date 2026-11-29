package com.smart.drop.analytics.interfaces.rest;

import com.smart.drop.analytics.application.services.UsagePatternService;
import com.smart.drop.analytics.domain.model.entities.UsagePattern;
import com.smart.drop.analytics.interfaces.rest.dto.CreateUsagePatternRequest;
import com.smart.drop.analytics.interfaces.rest.dto.UpdateUsagePatternStatusRequest;
import com.smart.drop.analytics.interfaces.rest.dto.UsagePatternResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para detección y gestión de patrones de consumo hídrico.
 */
@Tag(name = "Usage Patterns Detection", description = "Endpoints para registro y seguimiento de patrones de consumo anómalos o de optimización")
@RestController
@RequestMapping("/api/v1/analytics/patterns")
public class UsagePatternController {

    private final UsagePatternService usagePatternService;

    public UsagePatternController(UsagePatternService usagePatternService) {
        this.usagePatternService = usagePatternService;
    }

    @Operation(summary = "Listar patrones por usuario", description = "Retorna todos los patrones analíticos identificados para un usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colección de patrones obtenida")
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<UsagePatternResponse>> getByUserId(@PathVariable Integer userId) {
        List<UsagePatternResponse> data = usagePatternService.getByUserId(userId)
                .stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(data);
    }

    @Operation(summary = "Actualizar estado de atención del patrón", description = "Cambia el estado de un patrón a RESOLVED, DISMISSED, o INVESTIGATING.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado del patrón actualizado", content = @Content(schema = @Schema(implementation = UsagePatternResponse.class))),
            @ApiResponse(responseCode = "404", description = "Patrón no encontrado")
    })
    @PutMapping("/{patternId}/status")
    public ResponseEntity<UsagePatternResponse> updateStatus(
            @PathVariable Integer patternId,
            @Valid @RequestBody UpdateUsagePatternStatusRequest request
    ) {
        UsagePattern updated = usagePatternService.updateStatus(patternId, request.status());
        return ResponseEntity.ok(toResponse(updated));
    }

    private UsagePatternResponse toResponse(UsagePattern pattern) {
        return new UsagePatternResponse(
                pattern.patternId(),
                pattern.userId(),
                pattern.type(),
                pattern.title(),
                pattern.desc(),
                pattern.location(),
                pattern.impact(),
                pattern.tag(),
                pattern.time()
        );
    }
}
