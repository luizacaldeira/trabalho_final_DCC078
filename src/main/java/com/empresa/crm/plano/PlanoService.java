package com.empresa.crm.plano;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.empresa.crm.comum.RecursoNaoEncontradoException;
import com.empresa.crm.plano.dto.PlanoRequest;
import com.empresa.crm.plano.dto.PlanoResponse;

@Service
public class PlanoService {

    private final PlanoRepository planoRepository;

    public PlanoService(PlanoRepository planoRepository) {
        this.planoRepository = planoRepository;
    }

    @Transactional
    public PlanoResponse criar(PlanoRequest request) {
        Plano plano = new Plano(request.nome(), request.velocidadeMbps(), request.valor());
        return PlanoResponse.de(planoRepository.save(plano));
    }

    @Transactional(readOnly = true)
    public List<PlanoResponse> listar() {
        return planoRepository.findAll().stream()
                .map(PlanoResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public PlanoResponse buscar(Long id) {
        return PlanoResponse.de(buscarEntidade(id));
    }

    @Transactional
    public PlanoResponse atualizar(Long id, PlanoRequest request) {
        Plano plano = buscarEntidade(id);
        plano.setNome(request.nome());
        plano.setVelocidadeMbps(request.velocidadeMbps());
        plano.setValor(request.valor());
        return PlanoResponse.de(plano);
    }

    @Transactional
    public void remover(Long id) {
        planoRepository.delete(buscarEntidade(id));
    }

    private Plano buscarEntidade(Long id) {
        return planoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano não encontrado"));
    }
}
