package lk.ijse.bo.util;

import lk.ijse.dto.EnrollDTO;
import lk.ijse.entity.Enroll;

public class EnrollEntityConverter {

    // Converts DTO → Entity
    public static Enroll getEnroll(EnrollDTO enrollDTO) {
        Enroll enroll = new Enroll();
        enroll.setId(enrollDTO.getId());
        enroll.setDate(enrollDTO.getDate());
        enroll.setFee(enrollDTO.getFee());
        enroll.setMethod(enrollDTO.getMethod());
        enroll.setStatus(enrollDTO.getStatus());
        return enroll;
    }

    // Converts Entity → DTO
    public static EnrollDTO getEnrollDTO(Enroll enroll) {
        EnrollDTO enrollDTO = new EnrollDTO();
        enrollDTO.setId(enroll.getId());
        enrollDTO.setDate(enroll.getDate());
        enrollDTO.setFee(enroll.getFee());
        enrollDTO.setMethod(enroll.getMethod());
        enrollDTO.setStatus(enroll.getStatus());
        return enrollDTO;
    }
}
