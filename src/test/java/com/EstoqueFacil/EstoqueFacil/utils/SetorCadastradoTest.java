package com.EstoqueFacil.EstoqueFacil.utils;

import com.EstoqueFacil.EstoqueFacil.cluster.ClusterProperties;
import com.EstoqueFacil.EstoqueFacil.model.Endereco;
import com.EstoqueFacil.EstoqueFacil.model.Setor;
import com.EstoqueFacil.EstoqueFacil.service.SetorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SetorCadastradoTest {

    private boolean faltamSetores;
    private int chamadasCriacao;
    private ClusterProperties clusterProperties;
    private SetorCadastrado inicializador;

    @BeforeEach
    void setUp() {
        faltamSetores = true;
        chamadasCriacao = 0;
        clusterProperties = new ClusterProperties();

        SetorService fakeSetorService = new SetorService(null) {
            @Override
            public boolean faltamSetoresPadrao() {
                return faltamSetores;
            }

            @Override
            public List<Setor> criarSetoresPadrao(Endereco enderecoBase) {
                chamadasCriacao++;
                return List.of(new Setor(), new Setor(), new Setor());
            }
        };

        inicializador = new SetorCadastrado(fakeSetorService, clusterProperties);
    }

    @Test
    void deveCriarSetoresPadraoQuandoFaltarem() {
        inicializador.run(null);

        assertEquals(1, chamadasCriacao);
    }

    @Test
    void naoDeveCriarNadaQuandoOsSetoresJaExistem() {
        faltamSetores = false;

        inicializador.run(null);

        assertEquals(0, chamadasCriacao);
    }

    @Test
    void naoDeveCriarSetoresQuandoOClusterEstaAtivo() {
        clusterProperties.setEnabled(true);

        inicializador.run(null);

        assertEquals(0, chamadasCriacao);
    }

    @Test
    void devePossuirConfigurationEOrderAntesDoGerente() {
        assertNotNull(SetorCadastrado.class.getAnnotation(Configuration.class));
        assertEquals(1, SetorCadastrado.class.getAnnotation(Order.class).value());
        assertNotNull(GerenteCadastrado.class.getAnnotation(Configuration.class));
        assertEquals(2, GerenteCadastrado.class.getAnnotation(Order.class).value());
    }
}
