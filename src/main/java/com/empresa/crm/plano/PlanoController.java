package com.empresa.crm.plano;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.empresa.crm.plano.dto.PlanoRequest;
import com.empresa.crm.plano.dto.PlanoResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/planos")
public class PlanoController {

    private final PlanoService planoService;

    public PlanoController(PlanoService planoService) {
        this.planoService = planoService;
    }

    @PostMapping
    public ResponseEntity<PlanoResponse> criar(@Valid @RequestBody PlanoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(planoService.criar(request));
    }

    @GetMapping
    public List<PlanoResponse> listar() {
        return planoService.listar();
    }

    @GetMapping("/{id}")
    public PlanoResponse buscar(@PathVariable Long id) {
        return planoService.buscar(id);
    }

    @PutMapping("/{id}")
    public PlanoResponse atualizar(@PathVariable Long id, @Valid @RequestBody PlanoRequest request) {
        return planoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        planoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
