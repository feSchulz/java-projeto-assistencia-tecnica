package com.assitenciaTecnica.logos.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.assitenciaTecnica.logos.data.dto.PecaOrdemServicoDTO;
import com.assitenciaTecnica.logos.model.MaterialEstoque;
import com.assitenciaTecnica.logos.model.PecaOrdemServico;
import com.assitenciaTecnica.logos.model.enums.StatusMaterial;
import com.assitenciaTecnica.logos.repositories.MaterialEstoqueRepository;
import com.assitenciaTecnica.logos.repositories.PecaOrdemServicoRepository;

@Service
public class PecaOrdemServicoService {

    @Autowired
    private PecaOrdemServicoRepository pecaOrdemServicoRepository;
    @Autowired
    private MaterialEstoqueRepository materialEstoqueRepository;

    // Cadastra uma peça usada em uma ordem de serviço e dá baixa no estoque do material.
    // @Transactional: se algo falhar depois da baixa, o estoque volta ao que era.
    @Transactional
    public void salvar(PecaOrdemServicoDTO dto) {
        MaterialEstoque material = materialEstoqueRepository.findById(dto.getMaterial().getId())
                .orElseThrow(() -> new RuntimeException("Material não encontrado"));

        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new RuntimeException("Quantidade deve ser maior que zero");
        }
        if (material.getQuantidadeEstoque() < dto.getQuantidade()) {
            throw new RuntimeException("Quantidade em estoque insuficiente para o material " + material.getNome());
        }

        if (dto.getValorUnitario() == null) {
            dto.setValorUnitario(material.getValorUnitario());
        }
        dto.setValorTotal(dto.getValorUnitario().multiply(BigDecimal.valueOf(dto.getQuantidade())));
        if (dto.getStatus() == null) {
            dto.setStatus(StatusMaterial.NOVA);
        }

        material.setQuantidadeEstoque(material.getQuantidadeEstoque() - dto.getQuantidade());
        materialEstoqueRepository.save(material);

        PecaOrdemServico peca = montarPeca(dto, new PecaOrdemServico());
        pecaOrdemServicoRepository.save(peca);
    }

    // Atualiza a peça, devolvendo ao estoque a quantidade antiga e baixando a nova.
    @Transactional
    public void atualizar(PecaOrdemServicoDTO dto) {
        PecaOrdemServico existente = pecaOrdemServicoRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Peça de ordem de serviço não encontrada"));

        MaterialEstoque material = materialEstoqueRepository.findById(dto.getMaterial().getId())
                .orElseThrow(() -> new RuntimeException("Material não encontrado"));

        // devolve ao estoque a quantidade previamente reservada (mesmo material)
        if (existente.getMaterial().getId().equals(material.getId())) {
            material.setQuantidadeEstoque(material.getQuantidadeEstoque() + existente.getQuantidade());
        } else {
            // trocou de material: a quantidade reservada volta para o material antigo
            MaterialEstoque anterior = existente.getMaterial();
            anterior.setQuantidadeEstoque(anterior.getQuantidadeEstoque() + existente.getQuantidade());
            materialEstoqueRepository.save(anterior);
        }

        if (dto.getQuantidade() == null || dto.getQuantidade() <= 0) {
            throw new RuntimeException("Quantidade deve ser maior que zero");
        }
        if (material.getQuantidadeEstoque() < dto.getQuantidade()) {
            throw new RuntimeException("Quantidade em estoque insuficiente para o material " + material.getNome());
        }

        if (dto.getValorUnitario() == null) {
            dto.setValorUnitario(material.getValorUnitario());
        }
        dto.setValorTotal(dto.getValorUnitario().multiply(BigDecimal.valueOf(dto.getQuantidade())));
        if (dto.getStatus() == null) {
            dto.setStatus(existente.getStatus());
        }

        material.setQuantidadeEstoque(material.getQuantidadeEstoque() - dto.getQuantidade());
        materialEstoqueRepository.save(material);

        PecaOrdemServico peca = montarPeca(dto, existente);
        pecaOrdemServicoRepository.save(peca);
    }

    // Montagem manual (sem Dozer): o Dozer falha ao copiar MaterialEstoque -> Modelo.
    private PecaOrdemServico montarPeca(PecaOrdemServicoDTO dto, PecaOrdemServico peca) {
        peca.setId(dto.getId());
        peca.setOrdemServico(dto.getOrdemServico());
        peca.setMaterial(dto.getMaterial());
        peca.setQuantidade(dto.getQuantidade());
        peca.setValorUnitario(dto.getValorUnitario());
        peca.setValorTotal(dto.getValorTotal());
        peca.setStatus(dto.getStatus());
        return peca;
    }

    private PecaOrdemServicoDTO paraDTO(PecaOrdemServico peca) {
        PecaOrdemServicoDTO dto = new PecaOrdemServicoDTO();
        dto.setId(peca.getId());
        dto.setOrdemServico(peca.getOrdemServico());
        dto.setMaterial(peca.getMaterial());
        dto.setQuantidade(peca.getQuantidade());
        dto.setValorUnitario(peca.getValorUnitario());
        dto.setValorTotal(peca.getValorTotal());
        dto.setStatus(peca.getStatus());
        return dto;
    }

    private List<PecaOrdemServicoDTO> paraDTOs(List<PecaOrdemServico> lista) {
        return lista.stream().map(this::paraDTO).toList();
    }

    public PecaOrdemServicoDTO buscarPorId(Long id) {
        PecaOrdemServico peca = pecaOrdemServicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Peça de ordem de serviço não encontrada"));
        return paraDTO(peca);
    }

    public List<PecaOrdemServicoDTO> findAll() {
        return paraDTOs(pecaOrdemServicoRepository.findAll());
    }

    public List<PecaOrdemServicoDTO> buscarPorOrdemServico(Long ordemServicoId) {
        return paraDTOs(pecaOrdemServicoRepository.findByOrdemServico_Id(ordemServicoId));
    }

    // Exclui a peça e devolve a quantidade usada de volta ao estoque do material.
    @Transactional
    public void deletar(Long id) {
        PecaOrdemServico peca = pecaOrdemServicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Peça de ordem de serviço não encontrada"));

        MaterialEstoque material = materialEstoqueRepository.findById(peca.getMaterial().getId())
                .orElseThrow(() -> new RuntimeException("Material não encontrado"));
        material.setQuantidadeEstoque(material.getQuantidadeEstoque() + peca.getQuantidade());
        materialEstoqueRepository.save(material);

        pecaOrdemServicoRepository.delete(peca);
    }
}
