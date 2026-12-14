package com.EstoqueFacil.EstoqueFacil.service;

import com.EstoqueFacil.EstoqueFacil.model.Endereco;
import com.EstoqueFacil.EstoqueFacil.model.Funcionario;
import com.EstoqueFacil.EstoqueFacil.model.FuncionarioSetor;
import com.EstoqueFacil.EstoqueFacil.model.Setor;
import com.EstoqueFacil.EstoqueFacil.model.TipoSetor;
import com.EstoqueFacil.EstoqueFacil.repository.FuncionarioSetorRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FuncionarioSetorServiceTest {

    private final Setor gerencia = criarGerencia();
    private boolean setoresCriados;

    private static Setor criarGerencia() {
        Setor setor = new Setor();
        setor.setIdSetor(7);
        setor.setTipoSetor(TipoSetor.SETOR_GERENCIA);
        return setor;
    }

    private FuncionarioService fakeFuncionarioService() {
        return new FuncionarioService(null, null) {
            @Override
            public Funcionario cadastrarFuncionario(Funcionario funcionario, String senhaPura) {
                funcionario.setIdFuncionario(42);
                return funcionario;
            }
        };
    }

    private SetorService fakeSetorService(boolean faltam) {
        return new SetorService(null) {
            @Override
            public boolean faltamSetoresPadrao() {
                return faltam;
            }

            @Override
            public List<Setor> criarSetoresPadrao(Endereco enderecoBase) {
                setoresCriados = true;
                return List.of(gerencia);
            }

            @Override
            public Setor buscarSetorGerencia() {
                return gerencia;
            }
        };
    }

    @Test
    void deveVincularOGerenteInicialAoSetorDeGerencia() {
        FuncionarioSetorRepository repository = mock(FuncionarioSetorRepository.class);
        FuncionarioSetorService service =
                new FuncionarioSetorService(fakeFuncionarioService(), fakeSetorService(false), repository);

        Funcionario salvo = service.cadastrarGerenteInicial(new Funcionario(), "Teste@123");

        ArgumentCaptor<FuncionarioSetor> captor = ArgumentCaptor.forClass(FuncionarioSetor.class);
        verify(repository).save(captor.capture());
        FuncionarioSetor vinculo = captor.getValue();

        assertEquals(42, salvo.getIdFuncionario());
        assertSame(salvo, vinculo.getFuncionario());
        assertSame(gerencia, vinculo.getSetor());
        assertEquals(42, vinculo.getId().getIdFuncionario());
        assertEquals(7, vinculo.getId().getIdSetor());
        assertNotNull(vinculo.getId().getDataInicio());
        assertTrue(!setoresCriados);
    }

    @Test
    void deveCriarOsSetoresPadraoAntesDoVinculoQuandoFaltarem() {
        FuncionarioSetorRepository repository = mock(FuncionarioSetorRepository.class);
        FuncionarioSetorService service =
                new FuncionarioSetorService(fakeFuncionarioService(), fakeSetorService(true), repository);

        service.cadastrarGerenteInicial(new Funcionario(), "Teste@123");

        assertTrue(setoresCriados);
    }
}
