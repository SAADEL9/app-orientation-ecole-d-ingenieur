package com.micro.service.profileservice.mapper;

import com.micro.service.profileservice.dto.StudentProfileDto;
import com.micro.service.profileservice.entity.StudentProfile;

import java.math.BigDecimal;

public final class StudentProfileMapper {

    private StudentProfileMapper() {
    }

    public static StudentProfileDto toDto(StudentProfile profil, BigDecimal moyenne) {
        return new StudentProfileDto(
                "Bac",
                profil.getTypeBacOuDiplome(),
                profil.getAnneeBac(),
                profil.getMentionBac(),
                profil.getMoyenneBac(),
                profil.getMoyenneExamenRegional(),
                profil.getMoyenneExamenNational(),
                moyenne,
                profil.getVille(),
                true,
                profil.getModifieLe()
        );
    }
}
