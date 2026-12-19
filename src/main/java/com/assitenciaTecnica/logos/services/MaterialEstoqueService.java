package com.assitenciaTecnica.logos.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.assitenciaTecnica.logos.data.dto.MaterialEstoqueDTO;
import com.assitenciaTecnica.logos.data.dto.PaginaDTO;
import com.assitenciaTecnica.logos.model.MaterialEstoque;
import com.assitenciaTecnica.logos.repositories.MaterialEstoqueRepository;
import com.assitenciaTecnica.logos.repositories.PecaOrdemServicoRepository;

@Service
public class MaterialEstoqueService {

    @Autowired
    private MaterialEstoqueRepository materialEstoqueRepository;
    @Autowired
    private PecaOrdemServicoRepository pecaOrdemServicoRepository;

    // Montagem manual (sem Dozer): marca e modelo já vêm como entidades gerenciadas
    // do controller; o Dozer falha ao copiar esses objetos.
    private MaterialEstoque montarMaterial(MaterialEstoqueDTO dto) {
        MaterialEstoque material = new MaterialEstoque();
        material.setId(dto.getId());
        material.setNome(dto.getNome());
        material.setCodigo(dto.getCodigo());
        material.setDescricao(dto.getDescricao());
        material.setMarca(dto.getMarca());
        material.setModelo(dto.getModelo());
        material.setQuantidadeEstoque(dto.getQuantidadeEstoque());
        material.setEstoqueMinimo(dto.getEstoqueMinimo());
        material.setValorUnitario(dto.getValorUnitario());
        material.setStatus(dto.getStatus());
        return material;
    }

    private MaterialEstoqueDTO paraDTO(MaterialEstoque m) {
        MaterialEstoqueDTO dto = new MaterialEstoqueDTO();
        dto.setId(m.getId());
        dto.setNome(m.getNome());
        dto.setCodigo(m.getCodigo());
        dto.setDescricao(m.getDescricao());
        dto.setMarca(m.getMarca());
        dto.setModelo(m.getModelo());
        dto.setQuantidadeEstoque(m.getQuantidadeEstoque());
        dto.setEstoqueMinimo(m.getEstoqueMinimo());
        dto.setValorUnitario(m.getValorUnitario());
        dto.setStatus(m.getStatus());
        return dto;
    }

    private List<MaterialEstoqueDTO> paraDTOs(List<MaterialEstoque> lista) {
        return lista.stream().map(this::paraDTO).toList();
    }

    public void salvar(MaterialEstoqueDTO dto) {
        materialEstoqueRepository.save(montarMaterial(dto));
    }

    public MaterialEstoqueDTO buscarPorId(Long id) {
        MaterialEstoque material = materialEstoqueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Material não encontrado"));
        return paraDTO(material);
    }

    public void atualizar(MaterialEstoqueDTO dto) {
        MaterialEstoque material = montarMaterial(dto);
        // O DTO não traz o campo "ativo": mantém o valor já gravado.
        materialEstoqueRepository.findById(dto.getId())
                .ifPresent(existente -> material.setAtivo(existente.getAtivo()));
        materialEstoqueRepository.save(material);
    }

    /**
     * Exclusão lógica: material já usado em alguma ordem de serviço é só inativado; material
     * nunca usado é apagado de verdade.
     *
     * @return true se foi inativado, false se foi apagado
     */
    @Transactional
    public boolean deletar(Long id) {
        MaterialEstoque material = materialEstoqueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Material não encontrado"));

        if (pecaOrdemServicoRepository.existsByMaterial_Id(id)) {
            material.setAtivo(false);
            materialEstoqueRepository.save(material);
            return true;
        }
        materialEstoqueRepository.delete(material);
        return false;
    }

    public List<MaterialEstoqueDTO> findAll() {
        return paraDTOs(materialEstoqueRepository.findAllAtivos());
    }

    public PaginaDTO<MaterialEstoqueDTO> buscarPaginado(int page, int size, String q, boolean abaixoMinimo) {
        PageRequest pageable = PageRequest.of(
                PaginaDTO.paginaSegura(page), PaginaDTO.tamanhoSeguro(size),
                Sort.by(Sort.Direction.ASC, "nome"));
        Page<MaterialEstoque> resultado = materialEstoqueRepository.buscar(
                PaginaDTO.textoBusca(q), abaixoMinimo, pageable);
        return PaginaDTO.de(resultado, paraDTOs(resultado.getContent()));
    }

    public List<MaterialEstoqueDTO> buscarPorNome(String nome) {
        List<MaterialEstoque> materiais = materialEstoqueRepository.findByNomeContainingIgnoreCase(nome).stream()
                .filter(m -> !Boolean.FALSE.equals(m.getAtivo()))
                .toList();
        return paraDTOs(materiais);
    }
}
