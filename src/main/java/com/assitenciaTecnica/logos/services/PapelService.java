package com.assitenciaTecnica.logos.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.assitenciaTecnica.logos.data.dto.PapelDTO;
import com.assitenciaTecnica.logos.model.Papel;
import com.assitenciaTecnica.logos.repositories.PapelRepository;

@Service
public class PapelService {

    @Autowired
    private PapelRepository papelRepository;

    // Retorna só id/codigo/nome (sem a lista de funcionários) — o suficiente
    // para popular um <select> de papel no cadastro de Funcionário.
    public List<PapelDTO> findAll() {
        return papelRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void salvar(PapelDTO dto) {
        validarCodigoUnico(dto.getCodigo(), null);
        Papel papel = new Papel();
        papel.setCodigo(normalizarCodigo(dto.getCodigo()));
        papel.setNome(dto.getNome());
        papelRepository.save(papel);
    }

    @Transactional
    public void atualizar(PapelDTO dto) {
        Papel papel = papelRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Papel não encontrado"));
        validarCodigoUnico(dto.getCodigo(), dto.getId());
        papel.setCodigo(normalizarCodigo(dto.getCodigo()));
        papel.setNome(dto.getNome());
        papelRepository.save(papel);
    }

    // Não exclui papel que ainda está em uso por algum funcionário.
    @Transactional
    public void deletar(Long id) {
        Papel papel = papelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Papel não encontrado"));
        if (papel.getFuncionarios() != null && !papel.getFuncionarios().isEmpty()) {
            throw new RuntimeException("Papel está em uso por funcionários e não pode ser excluído");
        }
        papelRepository.delete(papel);
    }

    private void validarCodigoUnico(String codigo, Long idAtual) {
        if (codigo == null || codigo.isBlank()) {
            throw new RuntimeException("Código do papel é obrigatório");
        }
        String normalizado = normalizarCodigo(codigo);
        boolean duplicado = papelRepository.findAll().stream()
                .anyMatch(p -> normalizado.equals(p.getCodigo())
                        && (idAtual == null || !idAtual.equals(p.getId())));
        if (duplicado) {
            throw new RuntimeException("Já existe um papel com o código " + normalizado);
        }
    }

    private String normalizarCodigo(String codigo) {
        return codigo.trim().toLowerCase();
    }

    private PapelDTO toDto(Papel papel) {
        PapelDTO dto = new PapelDTO();
        dto.setId(papel.getId());
        dto.setCodigo(papel.getCodigo());
        dto.setNome(papel.getNome());
        return dto;
    }
}
