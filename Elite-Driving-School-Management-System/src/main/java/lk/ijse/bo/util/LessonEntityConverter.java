package lk.ijse.bo.util;

import lk.ijse.dto.LessonDTO;
import lk.ijse.entity.Lesson;

public class LessonEntityConverter {

    public static Lesson getLesson(LessonDTO lessonDTO) {
        Lesson lesson = new Lesson();
        lesson.setLesson_id(lessonDTO.getLesson_id());
        lesson.setLesson_name(lessonDTO.getLesson_name());
        lesson.setDate(lessonDTO.getDate());
        lesson.setTime(lessonDTO.getTime());
        lesson.setStatus(lessonDTO.getStatus());
        return lesson;
    }

    public static LessonDTO getLessonDTO(Lesson lesson) {
        LessonDTO lessonDTO = new LessonDTO();
        lessonDTO.setLesson_id(lesson.getLesson_id());
        lessonDTO.setLesson_name(lesson.getLesson_name());
        lessonDTO.setDate(lesson.getDate());
        lessonDTO.setTime(lesson.getTime());
        lessonDTO.setStatus(lesson.getStatus());
        return lessonDTO;
    }
}
