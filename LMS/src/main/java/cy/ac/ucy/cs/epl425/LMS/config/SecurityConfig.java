package cy.ac.ucy.cs.epl425.LMS.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;
import cy.ac.ucy.cs.epl425.LMS.model.UserAccount;
import cy.ac.ucy.cs.epl425.LMS.repository.UserAccountRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.util.Arrays;



@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return org.springframework.security.crypto.password.NoOpPasswordEncoder.getInstance();
    }

    @Bean
    public UserDetailsService userDetailsService(UserAccountRepository userRepo) {
        return username -> {
            
            UserAccount user = userRepo.findByUsername(username)
                    .orElseThrow(() ->
                            new UsernameNotFoundException("User not found: " + username));

            
            String[] roles = Arrays.stream(user.getRoles().split(","))
                    .map(String::trim)
                    .filter(r -> !r.isEmpty())
                    .toArray(String[]::new);


            return User.withUsername(user.getUsername())
                    .password(user.getPassword())  
                    .roles(roles)                   
                    .build();
        };
    }

    

  @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                
                .cors(Customizer.withDefaults())
                
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth
        
            .requestMatchers("/api/users/**").authenticated()

            
            .requestMatchers(HttpMethod.GET, "/api/**").permitAll()

            
            .requestMatchers("/api/**").authenticated()

            
            .anyRequest().permitAll()
    )


                .httpBasic(Customizer.withDefaults())
                .formLogin(form -> form.disable());

        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
    
        configuration.setAllowedOrigins(List.of("http://localhost", "http://127.0.0.1"));
        
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        
        configuration.setAllowedHeaders(List.of("*"));
    
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }



}
