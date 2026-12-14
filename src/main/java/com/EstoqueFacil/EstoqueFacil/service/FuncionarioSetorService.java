package com.EstoqueFacil.EstoqueFacil.service;

import com.EstoqueFacil.EstoqueFacil.model.Funcionario;
import com.EstoqueFacil.EstoqueFacil.model.FuncionarioSetor;
import com.EstoqueFacil.EstoqueFacil.model.FuncionarioSetorId;
import com.EstoqueFacil.EstoqueFacil.model.Setor;
import com.EstoqueFacil.EstoqueFacil.repository.FuncionarioSetorRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Regras que envolvem funcionário e setor ao mesmo tempo.
 */
@Service
public class FuncionarioSetorService {

    private final FuncionarioService funcionarioService;
    private final SetorService setorService;
    private final FuncionarioSetorRepository funcionarioSetorRepository;

    public FuncionarioSetorService(FuncionarioService funcionarioService,
                                   SetorService setorService,
                                   FuncionarioSetorRepository funcionarioSetorRepository) {
        this.funcionarioService = funcionarioService;
        this.setorService = setorService;
        this.funcionarioSetorRepository = funcionarioSetorRepository;
    }

    @Transactional
    public Funcionario cadastrarGerenteInicial(Funcionario gerente, String senhaPura) {
        if (setorService.faltamSetoresPadrao()) {
            setorService.criarSetoresPadrao(null);
        }
        Setor gerencia = setorService.buscarSetorGerencia();

        Funcionario gerenteSalvo = funcionarioService.cadastrarFuncionario(gerente, senhaPura);

        FuncionarioSetor vinculo = new FuncionarioSetor();
        vinculo.setFuncionario(gerenteSalvo);
        vinculo.setSetor(gerencia);
        vinculo.setId(new FuncionarioSetorId(
                gerenteSalvo.getIdFuncionario(),
                gerencia.getIdSetor(),
                LocalDate.now()
        ));
        funcionarioSetorRepository.save(vinculo);

        return gerenteSalvo;
    }
}
