package com.assitenciaTecnica.logos.services;


import com.assitenciaTecnica.logos.data.dto.ClienteDTO;
import com.assitenciaTecnica.logos.data.dto.PaginaDTO;
import com.assitenciaTecnica.logos.mapper.ObjectMapper;
import com.assitenciaTecnica.logos.model.Cliente;
import com.assitenciaTecnica.logos.model.Endereco;
import com.assitenciaTecnica.logos.model.Usuario;
import com.assitenciaTecnica.logos.repositories.ClienteRepository;
import com.assitenciaTecnica.logos.repositories.OrdemServicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private OrdemServicoRepository ordemServicoRepository;

    public void salvar(ClienteDTO dto) {
        Cliente cliente = montarCliente(dto);
        clienteRepository.save(cliente);
    }

    public List<ClienteDTO> buscar(String termo) {
        List<Cliente> modelCliente = clienteRepository.findByUsuario_NomeIgnoreCase(termo).stream()
                .filter(c -> !Boolean.FALSE.equals(c.getAtivo()))
                .toList();
        return paraDTOs(modelCliente);
    }

    public ClienteDTO buscarPorId(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
        return paraDTO(cliente);
    }

    public void atualizar(ClienteDTO dto) {
        Cliente cliente = montarCliente(dto);
        // O DTO não traz o campo "ativo": mantém o valor já gravado.
        clienteRepository.findById(dto.getId())
                .ifPresent(existente -> cliente.setAtivo(existente.getAtivo()));
        clienteRepository.save(cliente);
    }

    // Monta o Cliente (com Usuario e Endereco) campo a campo, sem o Dozer.
    // O Dozer falha ao copiar a entidade Cidade dentro do Endereco
    // ("Illegal object type for the method 'setCidade'"), então o grafo é montado aqui.
    // Converte Cliente -> ClienteDTO campo a campo, pelo mesmo motivo do montarCliente.
    private ClienteDTO paraDTO(Cliente c) {
        ClienteDTO dto = new ClienteDTO();
        dto.setId(c.getId());
        Usuario origem = c.getPessoa();
        if (origem != null) {
            Usuario usuario = new Usuario();
            usuario.setId(origem.getId());
            usuario.setNome(origem.getNome());
            usuario.setCpf(origem.getCpf());
            usuario.setTelefone(origem.getTelefone());
            usuario.setEmail(origem.getEmail());

            Endereco enderecoOrigem = origem.getEndereco();
            if (enderecoOrigem != null) {
                Endereco endereco = new Endereco();
                endereco.setId(enderecoOrigem.getId());
                endereco.setRua(enderecoOrigem.getRua());
                endereco.setNumero(enderecoOrigem.getNumero());
                endereco.setBairro(enderecoOrigem.getBairro());
                endereco.setComplemento(enderecoOrigem.getComplemento());
                endereco.setCep(enderecoOrigem.getCep());
                endereco.setCidade(enderecoOrigem.getCidade());
                usuario.setEndereco(endereco);
            }
            dto.setPessoa(usuario);
        }
        return dto;
    }

    private List<ClienteDTO> paraDTOs(List<Cliente> lista) {
        return lista.stream().map(this::paraDTO).toList();
    }

    private Cliente montarCliente(ClienteDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setId(dto.getId());

        Usuario origem = dto.getPessoa();
        if (origem != null) {
            Usuario usuario = new Usuario();
            usuario.setId(origem.getId());
            usuario.setNome(origem.getNome());
            usuario.setCpf(origem.getCpf());
            usuario.setTelefone(origem.getTelefone());
            usuario.setEmail(origem.getEmail());

            Endereco enderecoOrigem = origem.getEndereco();
            if (enderecoOrigem != null) {
                Endereco endereco = new Endereco();
                endereco.setId(enderecoOrigem.getId());
                endereco.setRua(enderecoOrigem.getRua());
                endereco.setNumero(enderecoOrigem.getNumero());
                endereco.setBairro(enderecoOrigem.getBairro());
                endereco.setComplemento(enderecoOrigem.getComplemento() == null ? "" : enderecoOrigem.getComplemento());
                endereco.setCep(enderecoOrigem.getCep());
                endereco.setCidade(enderecoOrigem.getCidade());
                usuario.setEndereco(endereco);
            }
            cliente.setPessoa(usuario);
        }
        return cliente;
    }

    // Só clientes ativos (os inativados ficam só no banco, preservando o histórico das OS).
    public List<ClienteDTO> findAll() {
        List<Cliente> modelCliente = clienteRepository.findAllAtivos();
        return paraDTOs(modelCliente);
    }

    public PaginaDTO<ClienteDTO> buscarPaginado(int page, int size, String q) {
        PageRequest pageable = PageRequest.of(
                PaginaDTO.paginaSegura(page), PaginaDTO.tamanhoSeguro(size),
                Sort.by(Sort.Direction.ASC, "usuario.nome"));
        Page<Cliente> resultado = clienteRepository.buscar(
                PaginaDTO.textoBusca(q), PaginaDTO.soDigitos(q), pageable);
        return PaginaDTO.de(resultado,
                paraDTOs(resultado.getContent()));
    }

    /**
     * Exclusão lógica: cliente com ordens de serviço é só inativado (some das listas, mas as
     * OS dele continuam com o histórico); cliente sem nenhuma OS é apagado de verdade.
     *
     * @return true se foi inativado, false se foi apagado
     */
    @Transactional
    public boolean deletar(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));

        if (ordemServicoRepository.existsByCliente_Id(id)) {
            cliente.setAtivo(false);
            clienteRepository.save(cliente);
            return true;
        }
        clienteRepository.delete(cliente);
        return false;
    }
}
