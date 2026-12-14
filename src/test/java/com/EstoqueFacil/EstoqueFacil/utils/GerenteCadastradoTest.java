package com.EstoqueFacil.EstoqueFacil.utils;

import com.EstoqueFacil.EstoqueFacil.model.Cargo;
import com.EstoqueFacil.EstoqueFacil.model.Funcionario;
import com.EstoqueFacil.EstoqueFacil.service.FuncionarioService;
import com.EstoqueFacil.EstoqueFacil.service.FuncionarioSetorService;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GerenteCadastradoTest {

    private List<Funcionario> funcionariosExistentes;
    private String ultimaSenhaRecebida;
    private GerenteCadastrado runner;

    @BeforeEach
    void setUp() {
        funcionariosExistentes = new ArrayList<>();
        ultimaSenhaRecebida = null;

        FuncionarioService fakeService = new FuncionarioService(null, null) {
            @Override
            public boolean existeGerente() {
                return funcionariosExistentes.stream().anyMatch(f -> f.getCargo() == Cargo.GERENTE);
            }
        };

        FuncionarioSetorService fakeSetorService = new FuncionarioSetorService(null, null, null) {
            @Override
            public Funcionario cadastrarGerenteInicial(Funcionario funcionario, String senhaPura) {
                ultimaSenhaRecebida = senhaPura;
                funcionario.setIdFuncionario(funcionariosExistentes.size() + 1);
                funcionariosExistentes.add(funcionario);
                return funcionario;
            }
        };

        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        runner = new GerenteCadastrado(fakeService, fakeSetorService, validator, new MockEnvironment());
    }

    @Test
    void deveCriarGerenteInicialQuandoNaoExisteNenhum() {
        GerenteCadastrado.InitialManagerData data = new GerenteCadastrado.InitialManagerData(
                "Administrador Inicial",
                "445.523.661-90",
                "admin@empresa.com",
                "Teste@123",
                "81999999999",
                "CELULAR",
                "50000-000",
                "Rua Central",
                "100",
                "Centro",
                "Recife",
                "pe",
                false
        );

        Funcionario criado = runner.createInitialManager(data);

        assertEquals(Cargo.GERENTE, criado.getCargo());
        assertEquals("44552366190", criado.getCpf());
        assertEquals("PE", criado.getEndereco().getEstado());
        assertEquals("50000000", criado.getEndereco().getCep());
        assertEquals("Teste@123", ultimaSenhaRecebida);
        assertEquals(1, funcionariosExistentes.size());
    }

    @Test
    void deveBloquearQuandoJaExisteGerenteESemPermitirMultiplos() {
        Funcionario existente = new Funcionario();
        existente.setCargo(Cargo.GERENTE);
        funcionariosExistentes.add(existente);

        GerenteCadastrado.InitialManagerData data = new GerenteCadastrado.InitialManagerData(
                "Outro Gerente",
                "44552366190",
                "outro@empresa.com",
                "Teste@123",
                "81999999999",
                "CELULAR",
                "50000000",
                "Rua Central",
                "100",
                "Centro",
                "Recife",
                "PE",
                false
        );

        assertThrows(IllegalStateException.class, () -> runner.createInitialManager(data));
    }

    @Test
    void devePermitirNovoGerenteQuandoFlagPermitirMultiplosAtiva() {
        Funcionario existente = new Funcionario();
        existente.setCargo(Cargo.GERENTE);
        funcionariosExistentes.add(existente);

        GerenteCadastrado.InitialManagerData data = new GerenteCadastrado.InitialManagerData(
                "Segundo Gerente",
                "44552366190",
                "segundo@empresa.com",
                "Teste@123",
                "81999999999",
                "CELULAR",
                "50000000",
                "Rua Central",
                "100",
                "Centro",
                "Recife",
                "PE",
                true
        );

        Funcionario criado = runner.createInitialManager(data);
        assertEquals(2, funcionariosExistentes.size());
        assertEquals("Segundo Gerente", criado.getNome());
    }

    @Test
    void deveRejeitarDadosInvalidosViaBeanValidation() {
        GerenteCadastrado.InitialManagerData data = new GerenteCadastrado.InitialManagerData(
                "Administrador",
                "11111111111", // CPF inválido
                "email-invalido",
                "Teste@123",
                "81999999999",
                "CELULAR",
                "50000000",
                "Rua Central",
                "100",
                "Centro",
                "Recife",
                "PE",
                false
        );

        assertThrows(IllegalArgumentException.class, () -> runner.createInitialManager(data));
    }
}
