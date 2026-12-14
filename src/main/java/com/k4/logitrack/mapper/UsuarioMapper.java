package com.k4.logitrack.mapper;

import com.k4.logitrack.dto.request.RegistroRequestDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.model.Persona;
import com.k4.logitrack.model.Usuario;
import org.springframework.stereotype.Component;

//Convierte los datos del usuario y su persona
@Component
public class UsuarioMapper {

    // Formulario de registro -> Persona (datos personales)
    public Persona registroToPersona(RegistroRequestDto dto, Ciudad ciudad) {
        if (dto == null) return null;
        Persona persona = new Persona();
        persona.setDocumento(dto.documento().trim());
        persona.setNombre(dto.nombre().trim());
        persona.setApellido(dto.apellido().trim());
        persona.setDireccion(dto.direccion().trim());
        persona.setCorreo(dto.correo().trim().toLowerCase());
        persona.setTelefono(dto.telefono());
        persona.setCiudad(ciudad);
        return persona;
    }

    // Usuario + su persona -> DTO (nunca se devuelve la contrasena)
    public UsuarioResponseDto entityToDto(Usuario usuario) {
        if (usuario == null) return null;
        Persona p = usuario.getPersona();
        Ciudad c = p.getCiudad();
        return new UsuarioResponseDto(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getRol(),
                usuario.getEstado(),
                p.getDocumento(),
                p.getNombre(),
                p.getApellido(),
                p.getDireccion(),
                p.getCorreo(),
                p.getTelefono(),
                c.getId(),
                c.getNombre(),
                usuario.getFechaRegistro(),
                usuario.getUltimoAcceso(),
                usuario.getGestionadoPor() == null ? null : usuario.getGestionadoPor().getUsername(),
                usuario.getFechaGestion());
    }
}
