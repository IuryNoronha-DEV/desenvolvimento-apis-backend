package br.com.techx.aula_sb.config;

import br.com.techx.aula_sb.service.JwtService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        System.out.println(
                "[JWT] " + request.getMethod()
                        + " " + request.getRequestURI()
                        + " | Authorization presente: "
                        + (authorization != null)
                        + " | Bearer válido no cabeçalho: "
                        + (authorization != null && authorization.startsWith("Bearer "))
        );

        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);

            try {
                System.out.println("[JWT] Iniciando validação do token...");

                Claims claims = jwtService.validarToken(token);

                System.out.println("[JWT] Token validado!");

                String usuarioId = claims.getSubject();
                String perfil = claims.get("perfil", String.class);

                System.out.println("[JWT] ID: " + usuarioId);
                System.out.println("[JWT] Perfil: " + perfil);

                var authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + perfil)
                );

                var authentication = new UsernamePasswordAuthenticationToken(
                        usuarioId,
                        null,
                        authorities
                );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                System.out.println("[JWT] Autenticação registrada no contexto.");

            } catch (Exception exception) {
                System.out.println("[JWT] FALHA NA VALIDAÇÃO:");
                exception.printStackTrace();
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}
