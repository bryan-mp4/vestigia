package co.edu.uts.vestigia.seguridad;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.StaticHeadersWriter;

import java.util.Map;

@Configuration
public class ConfiguracionSeguridad {

    private static final Map<String, String> INICIOS_POR_ROL = Map.of(
            "ROLE_ADMINISTRADOR", "/admin/inicio",
            "ROLE_VENDEDOR", "/vendedor/inicio",
            "ROLE_COMPRADOR", "/comprador/inicio",
            "ROLE_TASADOR", "/tasador/inicio",
            "ROLE_MODERADOR", "/moderador/inicio"
    );

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/", "/registro", "/login", "/403", "/error",
                                "/webjars/**", "/css/**", "/img/**", "/imagenes/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMINISTRADOR")
                        .requestMatchers("/vendedor/**").hasRole("VENDEDOR")
                        .requestMatchers("/comprador/**").hasRole("COMPRADOR")
                        .requestMatchers("/tasador/**").hasRole("TASADOR")
                        .requestMatchers("/moderador/**").hasRole("MODERADOR")
                        .requestMatchers("/disputas/**").hasAnyRole("COMPRADOR", "VENDEDOR")
                        .anyRequest().authenticated())
                .headers(headers -> headers
                        .contentTypeOptions(Customizer.withDefaults())
                        .frameOptions(frame -> frame.deny())
                        .referrerPolicy(referrer -> referrer
                                .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                        .addHeaderWriter(new StaticHeadersWriter("Permissions-Policy",
                                "geolocation=(), microphone=(), camera=()")))
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(redirigirSegunRol())
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll());
        return http.build();
    }

    private AuthenticationSuccessHandler redirigirSegunRol() {
        return (request, response, authentication) -> {
            String destino = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(INICIOS_POR_ROL::get)
                    .filter(ruta -> ruta != null)
                    .findFirst()
                    .orElse("/");
            response.sendRedirect(request.getContextPath() + destino);
        };
    }
}
