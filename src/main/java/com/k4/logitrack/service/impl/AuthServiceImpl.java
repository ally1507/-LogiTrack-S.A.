package com.k4.logitrack.service.impl;

import com.k4.logitrack.dto.request.LoginRequestDto;
import com.k4.logitrack.dto.request.RegistroRequestDto;
import com.k4.logitrack.dto.response.CiudadResponseDto;
import com.k4.logitrack.dto.response.LoginResponseDto;
import com.k4.logitrack.dto.response.UsuarioResponseDto;
import com.k4.logitrack.mapper.CiudadMapper;
import com.k4.logitrack.mapper.UsuarioMapper;
import com.k4.logitrack.model.Ciudad;
import com.k4.logitrack.model.Persona;
import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.repository.CiudadRepository;
import com.k4.logitrack.repository.PersonaRepository;
import com.k4.logitrack.repository.UsuarioRepository;
import com.k4.logitrack.security.JwtService;
import com.k4.logitrack.security.UsuarioActual;
import com.k4.logitrack.service.AuthService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

//Aqui se hace el inicio de sesion y el registro
@Service
public class AuthServiceImpl implements AuthService {

    private static final String CREDENCIALES_INVALIDAS = "Usuario o contrasena incorrectos";

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final CiudadRepository ciudadRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioMapper usuarioMapper;
    private final CiudadMapper ciudadMapper;
    private final UsuarioActual usuarioActual;
    private final int diasInactividad;

    public AuthServiceImpl(UsuarioRepository usuarioRepository, PersonaRepository personaRepository,
                           CiudadRepository ciudadRepository, PasswordEncoder passwordEncoder,
                           JwtService jwtService, UsuarioMapper usuarioMapper, CiudadMapper ciudadMapper,
                           UsuarioActual usuarioActual,
                           @Value("${logitrack.dias-inactividad}") int diasInactividad) {
        this.usuarioRepository = usuarioRepository;
        this.personaRepository = personaRepository;
        this.ciudadRepository = ciudadRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.usuarioMapper = usuarioMapper;
        this.ciudadMapper = ciudadMapper;
        this.usuarioActual = usuarioActual;
        this.diasInactividad = diasInactividad;
    }

    /**
     * Orden de validaciones del login:
     * 1. Usuario y contrasena correctos            -> si no: 401
     * 2. Cuenta PENDIENTE                          -> 403
     * 3. Cuenta INACTIVA                           -> 403
     * 4. Mas de 120 dias sin entrar -> se INACTIVA -> 403
     * 5. Todo bien: se actualiza ultimo acceso y se entrega el token
     *
     * noRollbackFor: si se inactiva por tiempo, ese cambio SI se guarda aunque se lance la excepcion.
     */
    @Override
    @Transactional(noRollbackFor = DisabledException.class)
    public LoginResponseDto login(LoginRequestDto dto) {
        Usuario usuario = usuarioRepository.findByUsername(dto.username().trim())
                .orElseThrow(() -> new BadCredentialsException(CREDENCIALES_INVALIDAS));

        if (!passwordEncoder.matches(dto.password(), usuario.getPassword())) {
            throw new BadCredentialsException(CREDENCIALES_INVALIDAS);
        }

        if (usuario.getEstado() == EstadoUsuario.PENDIENTE) {
            throw new DisabledException("Su cuenta esta PENDIENTE: un asesor debe aprobar su registro");
        }
        if (usuario.getEstado() == EstadoUsuario.INACTIVO) {
            throw new DisabledException("Su cuenta esta INACTIVA. Comuniquese con un asesor para reactivarla");
        }

        //Desde aqui las credenciales son correctas: los cambios quedan auditados a nombre de este usuario
        autenticarEnContexto(usuario);
        LocalDateTime ahora = LocalDateTime.now().withNano(0);

        if (fechaReferencia(usuario).isBefore(ahora.minusDays(diasInactividad))) {
            usuario.setEstado(EstadoUsuario.INACTIVO);
            usuario.setFechaGestion(ahora);
            usuarioRepository.save(usuario);
            throw new DisabledException("Su cuenta fue INACTIVADA automaticamente por llevar mas de "
                    + diasInactividad + " dias sin iniciar sesion. Comuniquese con un asesor");
        }

        usuario.setUltimoAcceso(ahora);
        usuarioRepository.save(usuario);

        String token = jwtService.generarToken(usuario.getUsername(), usuario.getRol().name());
        return new LoginResponseDto(token, "Bearer", jwtService.getExpiracionMinutos(),
                usuarioMapper.entityToDto(usuario));
    }

    /**
     * Formulario de registro: crea la Persona y su Usuario en estado PENDIENTE.
     * Un asesor (o un administrador) debe aprobarlo antes de poder iniciar sesion.
     */
    @Override
    @Transactional
    public UsuarioResponseDto registrar(RegistroRequestDto dto) {
        String username = dto.username().trim();

        if (usuarioRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("El usuario '" + username + "' ya esta en uso");
        }
        if (personaRepository.existsByDocumento(dto.documento().trim())) {
            throw new IllegalArgumentException("Ya existe una persona registrada con ese documento");
        }
        if (personaRepository.existsByCorreoIgnoreCase(dto.correo().trim())) {
            throw new IllegalArgumentException("Ya existe una persona registrada con ese correo");
        }

        Ciudad ciudad = ciudadRepository.findById(dto.ciudadId())
                .orElseThrow(() -> new EntityNotFoundException("La ciudad con id " + dto.ciudadId() + " no existe"));

        //La auditoria del registro queda a nombre de quien se esta registrando
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(username, null, List.of()));

        Persona persona = personaRepository.save(usuarioMapper.registroToPersona(dto, ciudad));

        Usuario usuario = new Usuario();
        usuario.setPersona(persona);
        usuario.setUsername(username);
        usuario.setPassword(passwordEncoder.encode(dto.password()));
        usuario.setRol(dto.rol());
        usuario.setEstado(EstadoUsuario.PENDIENTE);
        usuario.setFechaRegistro(LocalDateTime.now().withNano(0));

        return usuarioMapper.entityToDto(usuarioRepository.save(usuario));
    }

    //Datos de quien inicio sesion
    @Override
    @Transactional(readOnly = true)
    public UsuarioResponseDto perfilActual() {
        return usuarioMapper.entityToDto(usuarioActual.obtener());
    }

    //Ciudades para el formulario de registro
    @Override
    @Transactional(readOnly = true)
    public List<CiudadResponseDto> ciudadesDisponibles() {
        return ciudadRepository.findAll().stream().map(ciudadMapper::entityToDto).toList();
    }

    //Ultima vez que se supo del usuario: su ultimo acceso, o cuando lo aprobaron, o cuando se registro
    private LocalDateTime fechaReferencia(Usuario usuario) {
        if (usuario.getUltimoAcceso() != null) return usuario.getUltimoAcceso();
        if (usuario.getFechaGestion() != null) return usuario.getFechaGestion();
        return usuario.getFechaRegistro();
    }

    //Marca al usuario como el que esta haciendo los cambios
    private void autenticarEnContexto(Usuario usuario) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                usuario.getUsername(), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()))));
    }
}
