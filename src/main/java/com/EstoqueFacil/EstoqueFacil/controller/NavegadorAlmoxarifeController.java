package com.EstoqueFacil.EstoqueFacil.controller;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.EstoqueFacil.EstoqueFacil.model.*;
import com.EstoqueFacil.EstoqueFacil.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.EstoqueFacil.EstoqueFacil.service.LoteService;
import com.EstoqueFacil.EstoqueFacil.service.MovimentacaoService;
import com.EstoqueFacil.EstoqueFacil.service.ProdutoService;
import com.EstoqueFacil.EstoqueFacil.utils.AuthUtil;


@Controller
public class NavegadorAlmoxarifeController {

    @Autowired
    LoteService loteService;

    @Autowired
    LoteRepository loteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    MovimentacaoService movimentacaoService;

    @Autowired
    private AuthUtil authUtil;

    @Autowired
    private FuncionarioRepository funcionarioRepository;

    @Autowired
    private SetorRepository setorRepository;

    @Autowired
    private FuncionarioSetorRepository funcionarioSetorRepository;

    @Autowired
    private com.EstoqueFacil.EstoqueFacil.service.FornecedorService fornecedorService;

    @Autowired
    private MovimentacaoRepository movimentacaoRepository;

    @GetMapping("/dashboard-almoxarife")
    public String dashboardAlmoxarife(Model model) {

        if (!authUtil.isLogado())
            return "redirect:/login";

        LocalDate hoje = LocalDate.now();
        List<Movimentacao> movsHoje = movimentacaoRepository
                .findByDataMovimentacaoBetweenOrderByDataMovimentacaoDescIdMovimentacaoDesc(hoje, hoje);

        long entradasHoje = movsHoje.stream()
                .filter(m -> m.getTipo() == TipoMovimentacao.ENTRADA)
                .count();
        long saidasHoje = movsHoje.stream()
                .filter(m -> m.getTipo() == TipoMovimentacao.SAIDA)
                .count();
        long itensEmFalta = produtoRepository.countProdutosComEstoqueBaixo(0L);

        model.addAttribute("totalProdutos", produtoRepository.count());
        model.addAttribute("entradasHoje", entradasHoje);
        model.addAttribute("saidasHoje", saidasHoje);
        model.addAttribute("itensEmFalta", itensEmFalta);

        model.addAttribute("movimentacoes",
                movimentacaoService.buscarTodasMovimentacoes());


        return "telas-almoxarife/dashboard-almoxarife";
    }

    @GetMapping("/cadastrar-produto")
    public String cadastrarProduto(Model model) {

        if (!authUtil.isLogado())
            return "redirect:/login";

        if (!authUtil.hasRole("ROLE_ALMOXARIFADO"))
            return authUtil.getDashboardRedirect();

        model.addAttribute("fornecedores", fornecedorService.buscarTodosFornecedores());
        return "telas-almoxarife/cadastrar-produto";
    }

    @PostMapping("/produto/cadastrar-admin")
    public String cadastrarProduto(@ModelAttribute Produto produto) {

        produto.setDataCadastro(LocalDate.now());

        produtoService.cadastrarProduto(produto);

        return "redirect:/cadastrar-produto";
    }


    @GetMapping("/entrada-materiais")
    public String entradaMateriais(Model model) {

        if (!authUtil.isLogado())
            return "redirect:/login";

        if (!authUtil.hasRole("ROLE_ALMOXARIFADO"))
            return authUtil.getDashboardRedirect();

        model.addAttribute("lotes", loteRepository.findAll());

        return "telas-almoxarife/entrada-materiais";
    }

    @PostMapping("/entrada")
    public String registrarEntrada(@RequestParam Integer loteId,
                                   @RequestParam Integer quantidade,
                                   @RequestParam String descricao,
                                   @RequestParam String dataMovimentacao) {


        Movimentacao mov = new Movimentacao();
        mov.setStatus(Status.APROVADO);
        mov.setDescricao(descricao);
        mov.setDataMovimentacao(LocalDate.parse(dataMovimentacao));

        movimentacaoService.registrarEntrada(loteId, quantidade, mov);

        return "redirect:/entrada-materiais";
    }

    @GetMapping("/saidas-materiais")
    public String saidaMateriais(Model model) {

        if (!authUtil.isLogado())
            return "redirect:/login";

        if (!authUtil.hasRole("ROLE_ALMOXARIFADO"))
            return authUtil.getDashboardRedirect();
        model.addAttribute("lotes", loteService.buscarTodosLotes());

        model.addAttribute(
                "funcionariosSetores",
                funcionarioSetorRepository.buscarFuncionariosAtivos());



        return "telas-almoxarife/saidas-materiais";
    }

    @PostMapping("/saidas-materiais")
    public String registrarSaida(@RequestParam Integer loteId,
                                 @RequestParam Integer quantidade,
                                 @RequestParam Integer funcionarioId,
                                 @RequestParam Integer setorId,
                                 @RequestParam String observacoes) {


        Funcionario funcionario =
                funcionarioRepository.findById(funcionarioId).orElseThrow();

        Setor setor =
                setorRepository.findById(setorId).orElseThrow();

        movimentacaoService.registrarSaida(
                loteId,
                quantidade,
                funcionarioId,
                setorId,
                observacoes
        );

        return "redirect:/saidas-materiais";
    }
    @GetMapping("/inventario")
    public String inventario(Model model) {

        if (!authUtil.isLogado())
            return "redirect:/login";

        if (!authUtil.hasRole("ROLE_ALMOXARIFADO"))
            return authUtil.getDashboardRedirect();

        List<InventarioItem> inventario = loteRepository.resumirEstoquePorProduto()
            .stream()
            .map(resumo -> new InventarioItem(
                resumo.produto(), Math.toIntExact(resumo.quantidadeTotal())))
            .toList();

        List<String> categorias = Arrays.stream(ClassificacaoProduto.values())
                .map(Enum::name)
                .collect(Collectors.toList());

        int totalQuantidadeEstoque = inventario.stream()
                .mapToInt(InventarioItem::getQuantidadeTotal)
                .sum();

        model.addAttribute("inventario", inventario);
        model.addAttribute("categorias", categorias);
        model.addAttribute("totalQuantidadeEstoque", totalQuantidadeEstoque);

        return "telas-almoxarife/inventario";
    }


    public static class InventarioItem {
        public Produto produto;
        public int quantidadeTotal;

        public InventarioItem(Produto produto, int quantidadeTotal) {
            this.produto = produto;
            this.quantidadeTotal = quantidadeTotal;
        }

        public Produto getProduto() { return produto; }
        public int getQuantidadeTotal() { return quantidadeTotal; }
    }
}