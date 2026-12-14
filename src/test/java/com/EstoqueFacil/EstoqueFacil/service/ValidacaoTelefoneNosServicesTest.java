package com.EstoqueFacil.EstoqueFacil.service;

import com.EstoqueFacil.EstoqueFacil.exception.TelefoneInvalidoException;
import com.EstoqueFacil.EstoqueFacil.model.Endereco;
import com.EstoqueFacil.EstoqueFacil.model.Fornecedor;
import com.EstoqueFacil.EstoqueFacil.model.Funcionario;
import com.EstoqueFacil.EstoqueFacil.model.Telefone;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidacaoTelefoneNosServicesTest {

    private static Telefone telefoneInvalido() {
        Telefone telefone = new Telefone();
        telefone.setTelefone("123");
        telefone.setTipoTelefone("CELULAR");
        return telefone;
    }

    @Test
    void funcionarioServiceDeveRejeitarTelefoneInvalido() {
        FuncionarioService service = new FuncionarioService(null, null);

        Funcionario funcionario = new Funcionario();
        funcionario.setNome("Maria Silva");
        funcionario.setCpf("445.523.661-90");
        funcionario.setTelefone(List.of(telefoneInvalido()));

        assertThrows(TelefoneInvalidoException.class,
                () -> service.validarFuncionario(funcionario, "Teste@123"));
    }

    @Test
    void fornecedorServiceDeveRejeitarTelefoneInvalido() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        FornecedorService service = new FornecedorService(null, validator);

        Endereco endereco = new Endereco();
        endereco.setBairro("Centro");
        endereco.setCep("50000-000");
        endereco.setEstado("PE");
        endereco.setCidade("Recife");
        endereco.setRua("Rua Central");

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setCnpj("11.222.333/0001-81");
        fornecedor.setRazaoSocial("Fornecedor Exemplo Ltda");
        fornecedor.setEmail("contato@fornecedor.com");
        fornecedor.setEndereco(endereco);
        fornecedor.setTelefone(List.of(telefoneInvalido()));

        assertThrows(TelefoneInvalidoException.class, () -> service.validarFornecedor(fornecedor));
    }
}