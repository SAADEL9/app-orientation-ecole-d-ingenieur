package com.micro.service.profileservice.mapper;

import com.micro.service.profileservice.dto.NoteMatiereDto;
import com.micro.service.profileservice.dto.ReleveNotesDto;
import com.micro.service.profileservice.entity.NoteMatiere;
import com.micro.service.profileservice.entity.ReleveNotes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class ReleveNotesMapper {

    private ReleveNotesMapper() {
    }

    public static ReleveNotesDto toDto(ReleveNotes releve) {
        List<NoteMatiereDto> notes = releve.getNotes().stream()
                .map(note -> new NoteMatiereDto(
                        note.getId(),
                        note.getMatiereCode(),
                        note.getMatiere(),
                        note.getNote(),
                        note.getNoteMax(),
                        note.getCoefficient(),
                        note.getTypeEvaluation(),
                        note.getCategorie()
                ))
                .toList();
        return new ReleveNotesDto(
                releve.getId(),
                releve.getAnneeScolaire(),
                releve.getFiliereCode(),
                moyenne(releve.getNotes()),
                notes
        );
    }

    /** Notes ramenées sur 20 pour comparer des barèmes différents. */
    public static BigDecimal noteSur20(NoteMatiere note) {
        BigDecimal maximum = note.getNoteMax() == null || note.getNoteMax().signum() <= 0
                ? BigDecimal.valueOf(20)
                : note.getNoteMax();
        return note.getNote().multiply(BigDecimal.valueOf(20))
                .divide(maximum, 2, RoundingMode.HALF_UP);
    }

    /** Moyenne pondérée par les coefficients, arrondie au centième. */
    public static BigDecimal moyenne(List<NoteMatiere> notes) {
        BigDecimal somme = BigDecimal.ZERO;
        int totalCoefficients = 0;
        for (NoteMatiere note : notes) {
            if (note.getNote() == null || note.getCoefficient() == null || note.getCoefficient() <= 0) {
                continue;
            }
            somme = somme.add(noteSur20(note).multiply(BigDecimal.valueOf(note.getCoefficient())));
            totalCoefficients += note.getCoefficient();
        }
        if (totalCoefficients == 0) {
            return null;
        }
        return somme.divide(BigDecimal.valueOf(totalCoefficients), 2, RoundingMode.HALF_UP);
    }
}
