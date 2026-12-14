package com.EstoqueFacil.EstoqueFacil.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class EntidadesJpaTest {

    private static final CascadeType[] PERSIST_E_MERGE = {CascadeType.PERSIST, CascadeType.MERGE};

    // ---------- FuncionarioSetorId ----------

    @Test
    void funcionarioSetorIdDeveConsiderarDataInicioNoEquals() {
        FuncionarioSetorId a = new FuncionarioSetorId(1, 2, LocalDate.of(2026, 1, 10));
        FuncionarioSetorId mesmaChave = new FuncionarioSetorId(1, 2, LocalDate.of(2026, 1, 10));
        FuncionarioSetorId outraData = new FuncionarioSetorId(1, 2, LocalDate.of(2026, 2, 10));

        assertEquals(a, mesmaChave);
        assertEquals(a.hashCode(), mesmaChave.hashCode());
        assertNotEquals(a, outraData);
    }

    // ---------- Produto ----------

    @Test
    void produtosNovosSemIdNaoDevemSerIguaisEntreSi() {
        Produto a = new Produto();
        Produto b = new Produto();

        assertNotEquals(a, b);
        assertEquals(a, a);
    }

    @Test
    void produtosComMesmoIdDevemSerIguaisEHashEstavelAposGerarId() {
        Produto novo = new Produto();
        int hashAntes = novo.hashCode();

        novo.setIdProduto(5);
        Produto outro = new Produto();
        outro.setIdProduto(5);

        assertEquals(novo, outro);
        assertEquals(hashAntes, novo.hashCode());
        assertEquals(novo.hashCode(), outro.hashCode());

        outro.setIdProduto(6);
        assertNotEquals(novo, outro);
    }

    // ---------- Setters protegidos contra null ----------

    @Test
    void settersDevemAceitarNullSemLancarExcecao() {
        Endereco endereco = new Endereco();
        assertDoesNotThrow(() -> {
            endereco.setBairro(null);
            endereco.setCep(null);
            endereco.setEstado(null);
            endereco.setCidade(null);
            endereco.setRua(null);
        });
        assertNull(endereco.getCep());

        Fornecedor fornecedor = new Fornecedor();
        assertDoesNotThrow(() -> fornecedor.setCnpj(null));
        assertNull(fornecedor.getCnpj());

        Funcionario funcionario = new Funcionario();
        assertDoesNotThrow(() -> funcionario.setCpf(null));
        assertNull(funcionario.getCpf());

        Telefone telefone = new Telefone();
        assertDoesNotThrow(() -> telefone.setTelefone(null));
        assertNull(telefone.getTelefone());
    }

    @Test
    void settersDevemContinuarNormalizandoOsValores() {
        Endereco endereco = new Endereco();
        endereco.setCep(" 50000-000 ");
        endereco.setRua("  Rua Central ");

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setCnpj("11.222.333/0001-81");

        Funcionario funcionario = new Funcionario();
        funcionario.setCpf("445.523.661-90");

        assertEquals("50000000", endereco.getCep());
        assertEquals("Rua Central", endereco.getRua());
        assertEquals("11222333000181", fornecedor.getCnpj());
        assertEquals("44552366190", funcionario.getCpf());
    }

    // ---------- Telefone sem acoplamento com o service ----------

    @Test
    void telefoneSoNormalizaOsDigitosENaoValidaMais() {
        Telefone telefone = new Telefone();

        telefone.setTelefone("(81) 99999-9999");
        assertEquals("81999999999", telefone.getTelefone());

        // formato inválido não explode mais no setter; a validação acontece nos services
        assertDoesNotThrow(() -> telefone.setTelefone("123"));
        assertEquals("123", telefone.getTelefone());
    }

    // ---------- Mapeamento JPA ----------

    @Test
    void razaoSocialDeveTerColunaComTamanhoDoSizeMax() throws NoSuchFieldException {
        Column coluna = Fornecedor.class.getDeclaredField("razaoSocial").getAnnotation(Column.class);

        assertEquals(100, coluna.length());
    }

    @Test
    void cascadeDeFuncionarioEFornecedorDeveSerPersistEMerge() throws NoSuchFieldException {
        for (Class<?> tipo : new Class<?>[]{Funcionario.class, Fornecedor.class}) {
            Field telefone = tipo.getDeclaredField("telefone");
            Field endereco = tipo.getDeclaredField("endereco");

            assertArrayEquals(PERSIST_E_MERGE, telefone.getAnnotation(ManyToMany.class).cascade(), tipo.getSimpleName());
            assertArrayEquals(PERSIST_E_MERGE, endereco.getAnnotation(ManyToOne.class).cascade(), tipo.getSimpleName());
        }
    }
}
