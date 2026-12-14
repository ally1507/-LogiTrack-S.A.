package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.response.AuditoriaResponseDto;
import com.k4.logitrack.model.Auditoria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

//Convierte un cambio guardado en lo que se muestra al usuario
@Component
@RequiredArgsConstructor
public class AuditoriaMapper {

    //Jackson convierte el texto JSON guardado en la base en un Map para devolverlo como objeto
    private final ObjectMapper objectMapper;

    public AuditoriaResponseDto entityToDto(Auditoria a) {
        if (a == null) return null;
        return new AuditoriaResponseDto(
                a.getId(),
                a.getOperacion(),
                a.getFechaHora(),
                a.getUsuario(),
                a.getEntidad(),
                a.getEntidadId(),
                deJson(a.getValoresAnteriores()),
                deJson(a.getValoresNuevos()));
    }

    private Map<String, Object> deJson(String json) {
        if (json == null || json.isBlank()) return null;
        return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
    }
}
