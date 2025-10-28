package com.siakad.service;

import com.siakad.model.CourseGrade;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test untuk GradeCalculator
 * Tujuan:
 * - Menguji semua method dan semua kemungkinan cabang logika.
 * - Meningkatkan coverage JaCoCo hingga 90–100%.
 */
class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @Test
    void testCalculateGPAValidData() {
        List<CourseGrade> grades = List.of(
                new CourseGrade("IF101", 3, 4.0),
                new CourseGrade("IF102", 2, 3.0)
        );
        double gpa = calculator.calculateGPA(grades);
        assertEquals(3.6, gpa, 0.01);
    }

    @Test
    void testCalculateGPAInvalidGradePoint() {
        List<CourseGrade> grades = List.of(new CourseGrade("IF101", 3, 5.0));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateGPA(grades));
    }

    @Test
    void testCalculateGPAEmptyList() {
        List<CourseGrade> grades = List.of();
        assertEquals(0.0, calculator.calculateGPA(grades));
    }

    @Test
    void testCalculateGPANullList() {
        assertEquals(0.0, calculator.calculateGPA(null));
    }

    @Test
    void testCalculateGPANoCredits() {
        List<CourseGrade> grades = List.of(new CourseGrade("IF999", 0, 4.0));
        assertEquals(0.0, calculator.calculateGPA(grades));
    }

    @Test
    void testDetermineAcademicStatus_AllCases() {
        // Semester 1–2
        assertEquals("ACTIVE", calculator.determineAcademicStatus(2.1, 1));
        assertEquals("PROBATION", calculator.determineAcademicStatus(1.9, 2));

        // Semester 3–4
        assertEquals("ACTIVE", calculator.determineAcademicStatus(2.3, 3));   // >= 2.25
        assertEquals("PROBATION", calculator.determineAcademicStatus(2.1, 4)); // 2.0–2.24
        assertEquals("SUSPENDED", calculator.determineAcademicStatus(1.8, 3)); // < 2.0

        // Semester 5+
        assertEquals("ACTIVE", calculator.determineAcademicStatus(2.7, 5));    // >= 2.5
        assertEquals("PROBATION", calculator.determineAcademicStatus(2.1, 6)); // 2.0–2.49
        assertEquals("SUSPENDED", calculator.determineAcademicStatus(1.5, 8)); // < 2.0
    }

    @Test
    void testDetermineAcademicStatusInvalidInput() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.determineAcademicStatus(4.5, 3)); // GPA > 4
        assertThrows(IllegalArgumentException.class,
                () -> calculator.determineAcademicStatus(3.0, 0)); // semester < 1
        assertThrows(IllegalArgumentException.class,
                () -> calculator.determineAcademicStatus(-1.0, 2)); // GPA < 0
    }

    @Test
    void testCalculateMaxCredits_AllRanges() {
        assertEquals(24, calculator.calculateMaxCredits(3.2)); // >= 3.0
        assertEquals(21, calculator.calculateMaxCredits(2.6)); // 2.5–2.99
        assertEquals(18, calculator.calculateMaxCredits(2.1)); // 2.0–2.49
        assertEquals(15, calculator.calculateMaxCredits(1.8)); // < 2.0
    }

    @Test
    void testCalculateMaxCreditsInvalidGpa() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateMaxCredits(-1.0));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateMaxCredits(5.0));
    }
}