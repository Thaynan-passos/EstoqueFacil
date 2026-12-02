package com.EstoqueFacil.EstoqueFacil.utils;

import com.EstoqueFacil.EstoqueFacil.cluster.ClusterProperties;
import com.EstoqueFacil.EstoqueFacil.cluster.ClusterSyncAuthFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.EstoqueFacil.EstoqueFacil.service.AuthService;

@Configuration
public class SecurityConfig {

    private final AuthService authService;
    private final ClusterProperties clusterProperties;

    public SecurityConfig(AuthService authService, ClusterProperties clusterProperties) {
        this.authService = authService;
        this.clusterProperties = clusterProperties;
    }

    @Bean
    @Order(1)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public SecurityFilterChain clusterSyncSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/internal/sync/**")
                .csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(new ClusterSyncAuthFilter(clusterProperties), UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth.anyRequest().hasRole("CLUSTER_PEER"));
        return http.build();
    }

    @Bean
    @Order(2)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .userDetailsService(authService)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/recuperar-senha", "/recuperar-senha/**", "/error", "/actuator/health", "/css/**", "/js/**", "/images/**", "/static/**", "/favicon.ico").permitAll()
                        // GERENTE
                        .requestMatchers("/dashboard-gerente/**").hasRole("GERENTE")
                        .requestMatchers("/relatorio-financeiro/**").hasRole("GERENTE")
                        .requestMatchers("/relatorio/**").hasRole("GERENTE")
                        .requestMatchers("/cadastro/**").hasRole("GERENTE")
                        .requestMatchers("/cadastro-funcionario/**").hasRole("GERENTE")
                        .requestMatchers("/cadastrar-fornecedor/**").hasRole("GERENTE")
                        .requestMatchers("/gerenciar-setores/**").hasRole("GERENTE")
                        .requestMatchers("/desativar-funcionario/**").hasRole("GERENTE")
                        .requestMatchers("/analise-gerente/**").hasRole("GERENTE")
                        .requestMatchers("/requisicao/aprovar/**").hasRole("GERENTE")
                        .requestMatchers("/requisicao/rejeitar/**").hasRole("GERENTE")
                        .requestMatchers("/funcionario/**", "/fornecedor/**", "/setor/**", "/endereco/**", "/api/telefone/**", "/api/cluster/**").hasRole("GERENTE")

                        // ALMOXARIFE
                        .requestMatchers("/dashboard-almoxarife/**").hasRole("ALMOXARIFADO")
                        .requestMatchers("/controle-estoque/**").hasRole("ALMOXARIFADO")
                        .requestMatchers("/cadastrar-produto/**").hasRole("ALMOXARIFADO")
                        .requestMatchers("/produto/**", "/api/produto/**").hasRole("ALMOXARIFADO")
                        .requestMatchers("/entrada-materiais/**").hasRole("ALMOXARIFADO")
                        .requestMatchers("/entrada/**").hasRole("ALMOXARIFADO")
                        .requestMatchers("/inventario/**").hasRole("ALMOXARIFADO")
                        .requestMatchers("/saidas-materiais/**").hasRole("ALMOXARIFADO")
                        .requestMatchers("/lote/**", "/movimentar/**").hasRole("ALMOXARIFADO")

                        // FUNCIONÁRIO
                        .requestMatchers("/dashboard-funcionario/**").hasRole("FINANCEIRO")
                        .requestMatchers("/requisicoes/**").hasRole("FINANCEIRO")
                        .requestMatchers(HttpMethod.POST, "/requisicao").hasRole("FINANCEIRO")
                        .requestMatchers(HttpMethod.GET, "/requisicao/minhas", "/requisicao/historico").hasRole("FINANCEIRO")
                        .requestMatchers("/historico-requisicoes/**").hasRole("FINANCEIRO")
                        .requestMatchers("/minhas-solicitacoes/**").hasRole("FINANCEIRO")

                        // Demais endpoints administrativos de /requisicao (consulta por ID/data, edição e exclusão)
                        .requestMatchers("/requisicao/**").hasRole("GERENTE")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("cpf")
                        .passwordParameter("senha")
                        .successHandler((request, response, authentication) -> {

                            var authorities = authentication.getAuthorities();

                            boolean isGerente = authorities.stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_GERENTE"));

                            boolean isAlmoxarife = authorities.stream()
                                    .anyMatch(a -> a.getAuthority().equals("ROLE_ALMOXARIFADO"));

                            if (isGerente) {
                                response.sendRedirect("/dashboard-gerente");
                            } else if (isAlmoxarife) {
                                response.sendRedirect("/dashboard-almoxarife");
                            } else {
                                response.sendRedirect("/dashboard-funcionario");
                            }
                        })
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/login")
                        .permitAll()
                );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}