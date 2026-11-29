package com.empresa.crm.cliente;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.empresa.crm.cliente.dto.ClienteRequest;
import com.empresa.crm.cliente.dto.ClienteResponse;
import com.empresa.crm.comum.RecursoNaoEncontradoException;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest request) {
        String cpf = normalizarCpf(request.cpf());
        if (clienteRepository.existsByCpf(cpf)) {
            throw new IllegalStateException("Já existe um cliente com este CPF");
        }
        Cliente cliente = new Cliente(request.nome(), cpf, request.email(), request.segmento());
        return ClienteResponse.de(clienteRepository.save(cliente));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll().stream()
                .map(ClienteResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscar(Long id) {
        return ClienteResponse.de(buscarEntidade(id));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscarEntidade(id);
        String cpf = normalizarCpf(request.cpf());
        if (clienteRepository.existsByCpfAndIdNot(cpf, id)) {
            throw new IllegalStateException("Já existe um cliente com este CPF");
        }
        cliente.setNome(request.nome());
        cliente.setCpf(cpf);
        cliente.setEmail(request.email());
        cliente.setSegmento(request.segmento());
        return ClienteResponse.de(cliente);
    }

    @Transactional
    public void remover(Long id) {
        clienteRepository.delete(buscarEntidade(id));
    }

    private Cliente buscarEntidade(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
    }

    /** Guarda só os dígitos, para que "529.982.247-25" e "52998224725" sejam o mesmo CPF. */
    private static String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }
}
