package com.example.ucs067.studentmanagement.repository;

import com.example.ucs067.studentmanagement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    @Override
    @EntityGraph(attributePaths = "courses")
    List<Student> findAll();

    @Override
    @EntityGraph(attributePaths = "courses")
    List<Student> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "courses")
    Page<Student> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "courses")
    Optional<Student> findById(Integer id);

    @EntityGraph(attributePaths = "courses")
    List<Student> findByName(String name);

    @EntityGraph(attributePaths = "courses")
    List<Student> findByNameContaining(String keyword);

    @EntityGraph(attributePaths = "courses")
    List<Student> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Integer id);
}
