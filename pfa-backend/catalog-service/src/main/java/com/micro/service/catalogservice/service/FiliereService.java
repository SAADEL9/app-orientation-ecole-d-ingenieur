package com.micro.service.catalogservice.service;

import com.micro.service.catalogservice.dto.FiliereDetail;
import com.micro.service.catalogservice.dto.FiliereResume;
import com.micro.service.catalogservice.entity.Filiere;
import com.micro.service.catalogservice.exception.RessourceIntrouvableException;
import com.micro.service.catalogservice.mapper.FiliereMapper;
import com.micro.service.catalogservice.repository.FiliereRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FiliereService {

    public static final Set<String> CHAMPS_TRIABLES = Set.of("nom");

    private final FiliereRepository filiereRepository;

    public Page<FiliereResume> lister(Pageable pageable) {
        return filiereRepository.findAll(pageable)
                .map(FiliereMapper::toResume);
    }

    public FiliereDetail obtenir(Long id) {
        Filiere filiere = filiereRepository.findWithEcoleById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Filière " + id + " introuvable"));
        return FiliereMapper.toDetail(filiere);
    }
}
