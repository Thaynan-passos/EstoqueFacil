package com.EstoqueFacil.EstoqueFacil.service;

import com.EstoqueFacil.EstoqueFacil.exception.ObjetoNaoEncontrado;
import com.EstoqueFacil.EstoqueFacil.repository.EnderecoRepository;
import com.EstoqueFacil.EstoqueFacil.model.Endereco;
import com.EstoqueFacil.EstoqueFacil.exception.ErroDePreenchimentoInvalidoException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class EnderecoService {


    private final EnderecoRepository enderecoRepository;

    public EnderecoService(EnderecoRepository enderecoRepository) {
        this.enderecoRepository =  enderecoRepository;
    }


    public static void estadoValidar(String estado) {

        //apenas letras maiúsculas e exatas duas letras
        if (estado == null || !estado.matches("[A-Z]{2}")) {
            throw new ErroDePreenchimentoInvalidoException("\nO Estado deve ser a sigla (ex: PE, SP) em maiúsculo");
        }
    }

    public static void cepValidar(String cep){


        //exatos 8 dígitos
        if(cep == null || !cep.trim().matches("^\\d{5}-\\d{3}$|^\\d{8}$")){
            throw new ErroDePreenchimentoInvalidoException("\nO CEP deve conter exatamente 8 números");
        }


    }

    public static void bairroValidar(String bairro){


        if(bairro == null || bairro.length() < 2){
            throw new ErroDePreenchimentoInvalidoException("\nO nome do bairro é muito curto");
        }
    }

    public static void cidadeValidar(String cidade){

        if(cidade == null || cidade.length() < 3){
            throw new ErroDePreenchimentoInvalidoException("\nO nome da cidade é muito curto");
        }
    }

    public static void numeroCasaValidar(String numeroCasa){

        if(!numeroCasa.trim().matches("^[0-9]{1,5}([A-Za-z]|\\\\s[A-Za-z]|-A)?$")){
            throw new ErroDePreenchimentoInvalidoException("\nO número da casa é inválido");
        }
    }

    public Endereco cadastrarEndereco(Endereco endereco) {

        validarEndereco(endereco);

        return enderecoRepository.save(endereco);
    }

    public Endereco buscarPorId(int id) {

        return enderecoRepository.findById(id).orElseThrow(() -> new ObjetoNaoEncontrado("Nenhum endereço foi encontrado"));
    }

    public List<Endereco> buscarPorCep(String cep) {
        List<Endereco> enderecos = enderecoRepository.findByCep(cep);
        if (enderecos.isEmpty()) {
            throw new ObjetoNaoEncontrado("Não foi possível achar nenhum endereço ligado a esse cep");
        }
        return enderecos;
    }

    private Endereco buscarUnicoPorCep(String cep) {
        List<Endereco> enderecos = buscarPorCep(cep);
        if (enderecos.size() > 1) {
            throw new ErroDePreenchimentoInvalidoException("Existem " + enderecos.size()
                    + " endereços com o CEP " + cep + ". Utilize a atualização por ID.");
        }
        return enderecos.get(0);
    }

    public List<Endereco> buscarTodosEnderecos() {

        return this.enderecoRepository.findAll();
    }

    public Endereco atualizarEnderecoPorCep(String cep, Endereco dadosAtualizados) {

        Endereco enderecoAtualizado = buscarUnicoPorCep(cep);

        enderecoAtualizado.setBairro(dadosAtualizados.getBairro());
        enderecoAtualizado.setCidade(dadosAtualizados.getCidade());
        enderecoAtualizado.setEstado(dadosAtualizados.getEstado());
        enderecoAtualizado.setNumeroCasa(dadosAtualizados.getNumeroCasa());

        return enderecoRepository.save( enderecoAtualizado);
    }

    public Endereco atualizarEnderecoPorId(int id, Endereco dadosAtualizados) {

        Endereco enderecoAtualizado = buscarPorId(id);

        enderecoAtualizado.setBairro(dadosAtualizados.getBairro());
        enderecoAtualizado.setCidade(dadosAtualizados.getCidade());
        enderecoAtualizado.setEstado(dadosAtualizados.getEstado());
        enderecoAtualizado.setNumeroCasa(dadosAtualizados.getNumeroCasa());


        return enderecoRepository.save( enderecoAtualizado);

    }

    @Transactional
    public Endereco deletarPorId(int id) {
        Endereco endereco = enderecoRepository.findById(id)
                .orElseThrow(() -> new ObjetoNaoEncontrado("Não foi encontrado nenhum endereço"));
        enderecoRepository.delete(endereco);
        return endereco;
    }

    public void validarEndereco(Endereco endereco) {

        cepValidar(endereco.getCep());
        bairroValidar(endereco.getBairro());
        cidadeValidar(endereco.getCidade());
        numeroCasaValidar(endereco.getNumeroCasa());
        estadoValidar(endereco.getEstado());

    }


}
