package com.k4.logitrack.config;

import com.k4.logitrack.security.JwtFilter;
import com.k4.logitrack.security.RestAccessDeniedHandler;
import com.k4.logitrack.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuracion de seguridad:
 * - API sin sesiones (STATELESS): cada peticion trae su JWT.
 * - Solo login, registro y la lista de ciudades del formulario son publicos.
 * - Reglas por rol en las rutas + @PreAuthorize en los metodos (@EnableMethodSecurity).
 */
@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    //BCrypt: las contrasenas nunca se guardan en texto plano
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //El frontend corre aparte con Live Server (VS Code) en el puerto 5500
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://127.0.0.1:5500", "http://localhost:5500"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    //Reglas de acceso: que rutas son libres y cuales piden iniciar sesion
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                //Sin formularios ni cookies de sesion no aplica CSRF
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        //Publicos
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/auth/ciudades").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        //Gestion de usuarios: solo asesores y administradores
                        .requestMatchers("/api/usuarios/**").hasAnyRole("ADMIN", "ASESOR")
                        //Auditoria: solo administradores
                        .requestMatchers("/api/auditorias/**").hasRole("ADMIN")
                        //Crear, editar y eliminar catalogos: solo ADMIN (se revisa ANTES de validar el JSON)
                        .requestMatchers(HttpMethod.POST, "/api/ciudades/**", "/api/categorias/**", "/api/bodegas/**", "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/ciudades/**", "/api/categorias/**", "/api/bodegas/**", "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/ciudades/**", "/api/categorias/**", "/api/bodegas/**", "/api/productos/**").hasRole("ADMIN")
                        //Registrar movimientos: ADMIN o EMPLEADO (el asesor solo consulta)
                        .requestMatchers(HttpMethod.POST, "/api/movimientos/**").hasAnyRole("ADMIN", "EMPLEADO")
                        //Todo lo demas requiere token valido (y luego cada metodo valida el rol)
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
