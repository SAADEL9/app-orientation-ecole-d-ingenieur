package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.EcoleDetail;
import com.micro.service.catalogservice.dto.EcoleResume;
import com.micro.service.catalogservice.entity.EcoleIngenieur;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.mapper.EcoleMapper;
import com.micro.service.catalogservice.repository.EcoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EcoleService {

    public static final Set<String> CHAMPS_TRIABLES = Set.of("nom", "ville", "fraisScolaire");

    private final EcoleRepository ecoleRepository;

    public Page<EcoleResume> lister(Pageable pageable) {
        return ecoleRepository.findAll(pageable)
                .map(EcoleMapper::toResume);
    }

    public EcoleDetail obtenir(Long id) {
        EcoleIngenieur ecole = ecoleRepository.findWithFilieresById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("École " + id + " introuvable"));
        return EcoleMapper.toDetail(ecole);
    }
}
