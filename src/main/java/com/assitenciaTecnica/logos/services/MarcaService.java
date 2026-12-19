package com.assitenciaTecnica.logos.services;


import com.assitenciaTecnica.logos.data.dto.MarcaDTO;
import com.assitenciaTecnica.logos.mapper.ObjectMapper;
import com.assitenciaTecnica.logos.model.Marca;
import com.assitenciaTecnica.logos.model.Modelo;
import com.assitenciaTecnica.logos.repositories.MarcaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class MarcaService {

    @Autowired
    private MarcaRepository marcaRepository;

    public void salvar(MarcaDTO dto) {
        Marca marca = ObjectMapper.parseObject(dto, Marca.class);
        marcaRepository.save(marca);
    }

    public List<MarcaDTO> buscarPorNome(String nome) {
        List<Marca> marcas =  marcaRepository.findByNome(nome);
        return  ObjectMapper.parseListObjects(marcas, MarcaDTO.class);
    }

    public MarcaDTO buscarPorId(Long id) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Marca não encontrada"));

        return ObjectMapper.parseObject(marca, MarcaDTO.class);
    }

    // Atualiza a marca sobre a entidade gerenciada (sem Dozer). Modelos sem id são
    // criados; modelos com id continuam os mesmos registros já salvos.
    @Transactional
    public void atualizar(MarcaDTO dto) {
        Marca marca = marcaRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Marca não encontrada"));
        marca.setNome(dto.getNome());

        if (dto.getModelos() != null) {
            List<Modelo> novosModelos = new ArrayList<>();
            for (Modelo informado : dto.getModelos()) {
                if (informado.getId() != null) {
                    marca.getModelos().stream()
                            .filter(m -> informado.getId().equals(m.getId()))
                            .findFirst()
                            .ifPresent(novosModelos::add);
                } else {
                    Modelo novo = new Modelo();
                    novo.setNome(informado.getNome());
                    novo.setMarca(marca);
                    novosModelos.add(novo);
                }
            }
            marca.getModelos().clear();
            marca.getModelos().addAll(novosModelos);
        }
        marcaRepository.save(marca);
    }

    public void deletar(Long id) {
        marcaRepository.deleteById(id);
    }

    public List<MarcaDTO> buscarTodos() {
        List<Marca> marcas =  marcaRepository.findAll();
        return  ObjectMapper.parseListObjects(marcas, MarcaDTO.class);
    }
}