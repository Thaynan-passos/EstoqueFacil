package com.EstoqueFacil.EstoqueFacil.utils;

import com.EstoqueFacil.EstoqueFacil.cluster.ClusterProperties;
import com.EstoqueFacil.EstoqueFacil.model.Setor;
import com.EstoqueFacil.EstoqueFacil.service.SetorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

/**
 * Inicializador que garante a existência dos setores padrão (Gerência, Almoxarifado e Financeiro)
 * ao subir a aplicação. Só cria os setores que ainda não existem.
 *
 * <p>Executa com {@code @Order(1)}, antes do {@link GerenteCadastrado} ({@code @Order(2)}), que precisa
 * do setor de gerência. O {@code @Order} fica na classe porque o Spring Boot ordena os
 * {@link ApplicationRunner} pela anotação da classe, e não pela do método {@code @Bean}.</p>
 *
 * <p>Com o cluster Multi-Master ativo ele não cria nada: cada nó criaria seus próprios setores e
 * eles seriam replicados em duplicidade. Nesse modo os setores são criados uma única vez, pela tela
 * de cadastro de setores.</p>
 */
@Configuration(proxyBeanMethods = false)
@Order(1)
public class SetorCadastrado implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SetorCadastrado.class);

    private final SetorService setorService;
    private final ClusterProperties clusterProperties;

    public SetorCadastrado(SetorService setorService, ClusterProperties clusterProperties) {
        this.setorService = setorService;
        this.clusterProperties = clusterProperties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (clusterProperties.isEnabled()) {
            log.info("Cluster Multi-Master ativo: setores padrão não são criados automaticamente.");
            return;
        }

        if (!setorService.faltamSetoresPadrao()) {
            return;
        }

        List<Setor> criados = setorService.criarSetoresPadrao(null);
        log.info("Setores padrão criados na inicialização: {}", criados.size());
    }
}
