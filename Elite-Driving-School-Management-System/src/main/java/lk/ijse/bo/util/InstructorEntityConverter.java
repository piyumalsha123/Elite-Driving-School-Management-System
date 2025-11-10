package lk.ijse.bo.util;

import lk.ijse.dto.InstructorDTO;
import lk.ijse.entity.Instructor;

public class InstructorEntityConverter {

    public Instructor getInstructor(InstructorDTO instructorDTO) {
        Instructor instructor = new Instructor();
        instructor.setInstructor_id(instructorDTO.getInstructor_id());
        instructor.setInstructor_name(instructorDTO.getInstructor_name());
        instructor.setContact(instructorDTO.getContact());
        instructor.setEmail(instructorDTO.getEmail());
        return instructor;
    }

    public InstructorDTO getInstructorDTO(Instructor instructor) {
        InstructorDTO instructorDTO = new InstructorDTO();
        instructorDTO.setInstructor_id(instructor.getInstructor_id());
        instructorDTO.setInstructor_name(instructor.getInstructor_name());
        instructorDTO.setContact(instructor.getContact());
        instructorDTO.setEmail(instructor.getEmail());
        return instructorDTO;
    }
}
