package com.k4.logitrack.security;

import com.k4.logitrack.model.Usuario;
import com.k4.logitrack.model.enums.EstadoUsuario;
import com.k4.logitrack.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Se ejecuta una vez en cada peticion:
 * 1. Lee el header "Authorization: Bearer <token>".
 * 2. Valida el token (firma y expiracion).
 * 3. Busca el usuario en la base de datos: si ya no esta ACTIVO (lo despidieron
 *    o lo inactivaron) el token deja de servir aunque no haya vencido.
 * 4. Le dice a Spring Security quien es y que ROL tiene (ROLE_ADMIN, ROLE_ASESOR, ROLE_EMPLEADO).
 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    //Lee el token, verifica que sea valido y deja pasar con su rol
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            String username = jwtService.validarToken(token);

            if (username != null) {
                Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);

                if (usuario != null && usuario.getEstado() == EstadoUsuario.ACTIVO) {
                    //Aqui SI van los roles: es lo que usa @PreAuthorize y hasRole(...)
                    List<SimpleGrantedAuthority> roles =
                            List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()));

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(username, null, roles);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        //Siempre se continua la cadena; si no se autentico, Spring respondera 401
        chain.doFilter(request, response);
    }
}
