package hei.school;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import hei.school.application.NotFoundException;
import hei.school.application.StudentRepository;
import hei.school.domain.Student;

@RestController
public class StudentController {

    @Autowired
    private StudentRepository students;

    @Autowired
    private GradeReport gradeReport;

    @GetMapping("/students")
    public List<Map<String, Object>> list() {
        return students.findAll().stream().map(StudentController::toMap).toList();
    }

    private static Map<String, Object> toMap(Student s) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", s.id());
        map.put("reference", s.reference());
        map.put("full_name", s.fullName());
        map.put("email", s.email());
        map.put("phone", s.phone());
        map.put("cohort", s.cohort());
        return map;
    }

    @GetMapping("/students/{id}/transcript")
    public ResponseEntity<?> transcript(@PathVariable long id) {
        Map<String, Object> report = gradeReport.build(id);
        if (report == null) {
            throw new NotFoundException("Étudiant introuvable");
        }
        return ResponseEntity.ok(report);
    }
}