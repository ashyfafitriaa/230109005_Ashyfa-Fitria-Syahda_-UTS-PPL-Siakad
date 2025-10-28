package com.siakad.service;

import com.siakad.exception.*;
import com.siakad.model.Course;
import com.siakad.model.Enrollment;
import com.siakad.model.Student;
import com.siakad.repository.CourseRepository;
import com.siakad.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit test untuk EnrollmentService
 * Tujuan: Mencakup seluruh jalur logika dan exception handling
 * agar mencapai >95% code coverage (idealnya 100%)
 */
class EnrollmentServiceTest {

    private StudentRepository studentRepository;
    private CourseRepository courseRepository;
    private NotificationService notificationService;
    private GradeCalculator gradeCalculator;
    private EnrollmentService enrollmentService;

    @BeforeEach
    void setup() {
        studentRepository = mock(StudentRepository.class);
        courseRepository = mock(CourseRepository.class);
        notificationService = mock(NotificationService.class);
        gradeCalculator = mock(GradeCalculator.class);
        enrollmentService = new EnrollmentService(studentRepository, courseRepository, notificationService, gradeCalculator);
    }

    @Test
    void testEnrollCourse_Success() {
        Student student = new Student("S001", "Mingyu", "mingyu@kampus.ac.id",
                "Informatika", 5, 3.5, "ACTIVE");
        Course course = new Course("IF101", "Pemrograman Dasar", 3, 40, 10, "Dr. Budi");

        when(studentRepository.findById("S001")).thenReturn(student);
        when(courseRepository.findByCourseCode("IF101")).thenReturn(course);
        when(courseRepository.isPrerequisiteMet("S001", "IF101")).thenReturn(true);

        Enrollment enrollment = enrollmentService.enrollCourse("S001", "IF101");

        assertNotNull(enrollment.getEnrollmentId());
        assertEquals("S001", enrollment.getStudentId());
        assertEquals("IF101", enrollment.getCourseCode());
        assertEquals("APPROVED", enrollment.getStatus());
        assertTrue(enrollment.getEnrollmentDate().isBefore(LocalDateTime.now().plusSeconds(2)));

        verify(courseRepository).update(course);
        verify(notificationService).sendEmail(eq("mingyu@kampus.ac.id"), anyString(), contains("Pemrograman Dasar"));
    }

    @Test
    void testEnrollCourse_StudentNotFound() {
        when(studentRepository.findById("S999")).thenReturn(null);

        StudentNotFoundException ex = assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.enrollCourse("S999", "IF404"));

        assertTrue(ex.getMessage().contains("S999"));
    }

    @Test
    void testEnrollCourse_StudentSuspended() {
        Student student = new Student("S002", "Dina", "dina@kampus.ac.id",
                "Sistem Informasi", 3, 3.2, "SUSPENDED");

        when(studentRepository.findById("S002")).thenReturn(student);

        assertThrows(EnrollmentException.class,
                () -> enrollmentService.enrollCourse("S002", "IF102"));
    }

    @Test
    void testEnrollCourse_CourseNotFound() {
        Student student = new Student("S003", "Andi", "andi@kampus.ac.id",
                "Informatika", 3, 3.1, "ACTIVE");

        when(studentRepository.findById("S003")).thenReturn(student);
        when(courseRepository.findByCourseCode("IF777")).thenReturn(null);

        CourseNotFoundException ex = assertThrows(CourseNotFoundException.class,
                () -> enrollmentService.enrollCourse("S003", "IF777"));

        assertTrue(ex.getMessage().contains("IF777"));
    }

    @Test
    void testEnrollCourse_CourseFull() {
        Student student = new Student("S004", "Budi", "budi@kampus.ac.id",
                "Teknik Komputer", 4, 3.2, "ACTIVE");
        Course course = new Course("IF202", "Algoritma", 3, 30, 30, "Dr. Maya");

        when(studentRepository.findById("S004")).thenReturn(student);
        when(courseRepository.findByCourseCode("IF202")).thenReturn(course);

        assertThrows(CourseFullException.class,
                () -> enrollmentService.enrollCourse("S004", "IF202"));
    }

    @Test
    void testEnrollCourse_PrerequisiteNotMet() {
        Student student = new Student("S005", "Lina", "lina@kampus.ac.id",
                "Sistem Informasi", 5, 3.0, "ACTIVE");
        Course course = new Course("IF203", "Basis Data", 3, 40, 10, "Dr. Rudi");

        when(studentRepository.findById("S005")).thenReturn(student);
        when(courseRepository.findByCourseCode("IF203")).thenReturn(course);
        when(courseRepository.isPrerequisiteMet("S005", "IF203")).thenReturn(false);

        assertThrows(PrerequisiteNotMetException.class,
                () -> enrollmentService.enrollCourse("S005", "IF203"));
    }

    @Test
    void testValidateCreditLimit_Success() {
        Student student = new Student("S006", "Nina", "nina@kampus.ac.id",
                "Informatika", 6, 3.8, "ACTIVE");
        when(studentRepository.findById("S006")).thenReturn(student);
        when(gradeCalculator.calculateMaxCredits(3.8)).thenReturn(24);

        boolean result = enrollmentService.validateCreditLimit("S006", 20);
        assertTrue(result);

        verify(studentRepository).findById("S006");
        verify(gradeCalculator).calculateMaxCredits(3.8);
    }

    @Test
    void testValidateCreditLimit_ExceedsLimit() {
        Student student = new Student("S007", "Rafi", "rafi@kampus.ac.id",
                "Informatika", 4, 3.2, "ACTIVE");
        when(studentRepository.findById("S007")).thenReturn(student);
        when(gradeCalculator.calculateMaxCredits(3.2)).thenReturn(20);

        boolean result = enrollmentService.validateCreditLimit("S007", 24);
        assertFalse(result);
    }

    @Test
    void testValidateCreditLimit_StudentNotFound() {
        when(studentRepository.findById("S888")).thenReturn(null);

        assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.validateCreditLimit("S888", 20));
    }

    @Test
    void testDropCourse_Success() {
        Student student = new Student("S010", "Lia", "lia@kampus.ac.id",
                "Sistem Informasi", 5, 3.2, "ACTIVE");
        Course course = new Course("IF104", "Jaringan Komputer", 3, 40, 25, "Dr. Rudi");

        when(studentRepository.findById("S010")).thenReturn(student);
        when(courseRepository.findByCourseCode("IF104")).thenReturn(course);

        enrollmentService.dropCourse("S010", "IF104");

        verify(courseRepository).update(course);
        verify(notificationService).sendEmail(eq("lia@kampus.ac.id"), anyString(), contains("Jaringan Komputer"));
    }

    @Test
    void testDropCourse_StudentNotFound() {
        when(studentRepository.findById("S011")).thenReturn(null);

        StudentNotFoundException ex = assertThrows(StudentNotFoundException.class,
                () -> enrollmentService.dropCourse("S011", "IF105"));

        assertEquals("Student not found", ex.getMessage());
    }

    @Test
    void testDropCourse_CourseNotFound() {
        Student student = new Student("S012", "Rina", "rina@kampus.ac.id",
                "Teknik Komputer", 5, 3.3, "ACTIVE");
        when(studentRepository.findById("S012")).thenReturn(student);
        when(courseRepository.findByCourseCode("IF999")).thenReturn(null);

        CourseNotFoundException ex = assertThrows(CourseNotFoundException.class,
                () -> enrollmentService.dropCourse("S012", "IF999"));

        assertEquals("Course not found", ex.getMessage());
    }
}
