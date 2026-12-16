package hei.school.application;

import java.util.List;
import java.util.Optional;
import hei.school.domain.Student;

public interface StudentRepository {
    List<Student> findAll();
    Optional<Student> findById(long id);
    boolean exists(long id);
}
