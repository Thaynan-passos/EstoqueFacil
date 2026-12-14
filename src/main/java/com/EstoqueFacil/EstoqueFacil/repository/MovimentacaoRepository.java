package com.EstoqueFacil.EstoqueFacil.repository;

import com.EstoqueFacil.EstoqueFacil.model.Movimentacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

import java.util.List;

@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Integer> {

    List<Movimentacao> findByDataMovimentacao(LocalDate dataMovimentacao);
        List<Movimentacao> findTop5ByOrderByDataMovimentacaoDescIdMovimentacaoDesc();
        List<Movimentacao> findAllByOrderByDataMovimentacaoDescIdMovimentacaoDesc();
        List<Movimentacao> findByDataMovimentacaoBetweenOrderByDataMovimentacaoDescIdMovimentacaoDesc(
            LocalDate dataInicio, LocalDate dataFim);
        List<Movimentacao> findByDataMovimentacaoGreaterThanEqualOrderByDataMovimentacaoDescIdMovimentacaoDesc(
            LocalDate dataInicio);
        List<Movimentacao> findByDataMovimentacaoLessThanEqualOrderByDataMovimentacaoDescIdMovimentacaoDesc(
            LocalDate dataFim);

}

