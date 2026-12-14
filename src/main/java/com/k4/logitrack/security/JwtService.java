package com.k4.logitrack.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

/**
 * Genera y valida los JSON Web Token.
 * La clave secreta y el tiempo de expiracion vienen de application.properties
 * (en produccion la clave va en una variable de entorno: JWT_SECRETO).
 */
@Service
public class JwtService {

    private final String secreto;
    private final long expiracion;

    public JwtService(@Value("${jwt.secreto}") String secreto,
                      @Value("${jwt.expiracion}") long expiracion) {
        this.secreto = secreto;
        this.expiracion = expiracion;
    }

    //Clave secreta con la que se firman los tokens
    private Key getKey() {
        return Keys.hmacShaKeyFor(secreto.getBytes());
    }

    /**
     * El token lleva:
     * - subject: el username
     * - rol: ADMIN / ASESOR / EMPLEADO (para que el front sepa que mostrar)
     * - fecha de creacion y de expiracion
     * - firma HS256
     */
    public String generarToken(String username, String rol) {
        return Jwts.builder()
                .setSubject(username)
                .claim("rol", rol)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expiracion))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Valida firma y expiracion. Si todo esta bien devuelve el username, si no devuelve null.
     */
    public String validarToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (Exception e) {
            return null;
        }
    }

    //Minutos que dura el token
    public long getExpiracionMinutos() {
        return expiracion / 60000;
    }
}
