package com.micro.service.profileservice.mapper;

import com.micro.service.profileservice.dto.StudentProfileDto;
import com.micro.service.profileservice.entity.StudentProfile;

public final class StudentProfileMapper {

    private StudentProfileMapper() {
    }

    public static StudentProfileDto toDto(StudentProfile profil) {
        return new StudentProfileDto(
                profil.getNiveauEtudes(),
                profil.getTypeBacOuDiplome(),
                profil.getMoyenne(),
                profil.getVille(),
                true,
                profil.getModifieLe()
        );
    }
}
