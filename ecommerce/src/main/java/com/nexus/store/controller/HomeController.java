package com.nexus.store.controller;

import com.nexus.store.service.ProdutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final ProdutoService produtoService;

    @GetMapping("/")
    public String index(Model model,
                        @RequestParam(required = false) String marca,
                        @RequestParam(required = false) String modelo,
                        @RequestParam(required = false) Double precoMax) {

        var produtos = (marca != null || modelo != null || precoMax != null)
                ? produtoService.buscar(marca, modelo, precoMax)
                : produtoService.listarTodos();

        model.addAttribute("produtos", produtos);
        return "index";
    }
}
