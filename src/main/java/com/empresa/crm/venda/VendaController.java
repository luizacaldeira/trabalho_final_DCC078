package com.empresa.crm.venda;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.crm.venda.dto.VendaRequest;
import com.empresa.crm.venda.dto.VendaResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/vendas")
public class VendaController {

    private final VendaService vendaService;

    public VendaController(VendaService vendaService) {
        this.vendaService = vendaService;
    }

    @PostMapping
    public ResponseEntity<VendaResponse> criar(@Valid @RequestBody VendaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vendaService.criar(request));
    }

    @GetMapping
    public List<VendaResponse> listar() {
        return vendaService.listar();
    }

    @GetMapping("/{id}")
    public VendaResponse buscar(@PathVariable Long id) {
        return vendaService.buscar(id);
    }

    @PostMapping("/{id}/negociar")
    public VendaResponse negociar(@PathVariable Long id) {
        return vendaService.negociar(id);
    }

    @PostMapping("/{id}/fechar")
    public VendaResponse fechar(@PathVariable Long id) {
        return vendaService.fechar(id);
    }

    @PostMapping("/{id}/cancelar")
    public VendaResponse cancelar(@PathVariable Long id) {
        return vendaService.cancelar(id);
    }
}
