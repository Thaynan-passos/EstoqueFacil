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

import jakarta.servlet.http.HttpSession;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.core.Ordered;
import org.springframework.security.core.context.SecurityContextHolder;
import com.EstoqueFacil.EstoqueFacil.service.AuthService;

@Configuration
public class SecurityConfig {

    private final AuthService authService;
    private final ClusterProperties clusterProperties;
    private final TabAwareSecurityContextRepository tabAwareSecurityContextRepository;
    private final TabAwareCsrfTokenRepository tabAwareCsrfTokenRepository;

    public SecurityConfig(
            AuthService authService,
            ClusterProperties clusterProperties,
            TabAwareSecurityContextRepository tabAwareSecurityContextRepository,
            TabAwareCsrfTokenRepository tabAwareCsrfTokenRepository
    ) {
        this.authService = authService;
        this.clusterProperties = clusterProperties;
        this.tabAwareSecurityContextRepository = tabAwareSecurityContextRepository;
        this.tabAwareCsrfTokenRepository = tabAwareCsrfTokenRepository;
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
                .securityContext(sc -> sc.securityContextRepository(tabAwareSecurityContextRepository))
                .csrf(csrf -> csrf.csrfTokenRepository(tabAwareCsrfTokenRepository))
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

                            String targetUrl;
                            if (isGerente) {
                                targetUrl = "/dashboard-gerente";
                            } else if (isAlmoxarife) {
                                targetUrl = "/dashboard-almoxarife";
                            } else {
                                targetUrl = "/dashboard-funcionario";
                            }
                            String tabId = TabSessionSupport.resolveTabId(request);
                            targetUrl = TabSessionSupport.appendTabParam(targetUrl, tabId, request.getServerName());
                            response.sendRedirect(response.encodeRedirectURL(targetUrl));
                        })
                        .permitAll()
                )

                .logout(logout -> logout
                        .invalidateHttpSession(false)
                        .addLogoutHandler((request, response, authentication) -> {
                            String tabId = TabSessionSupport.resolveTabId(request);
                            if (tabId != null) {
                                tabAwareSecurityContextRepository.clearTabContext(request, tabId);
                                tabAwareCsrfTokenRepository.clearTabToken(request, tabId);
                            }
                            SecurityContextHolder.clearContext();
                            if (!tabAwareSecurityContextRepository.hasRemainingTabs(request)) {
                                HttpSession session = request.getSession(false);
                                if (session != null) {
                                    session.invalidate();
                                }
                            }
                        })
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.sendRedirect("/login"))
                        .permitAll()
                );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public FilterRegistrationBean<TabSessionFilter> tabSessionFilterRegistration() {
        FilterRegistrationBean<TabSessionFilter> registration = new FilterRegistrationBean<>(new TabSessionFilter());
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
        return registration;
    }
}