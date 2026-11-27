package mn.edu.must.sqat;

// Таны даалгавар: PIT-ээр амьд үлдсэн мутантуудыг олж,
// тестүүдийг ХҮЧТЭЙ болгож mutation score-ийг өсгөх.

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScholarshipCalculatorTest {

    ScholarshipCalculator calc;

    @BeforeEach
    void setUp() { calc = new ScholarshipCalculator(); }

    // ---- letterGrade: яг утгыг шалгана (B1) ----

    @Test
    void letterGrade_returnsExactGradeForEachRange() {
        assertEquals("A", calc.letterGrade(95));
        assertEquals("B", calc.letterGrade(85));
        assertEquals("C", calc.letterGrade(75));
        assertEquals("D", calc.letterGrade(65));
        assertEquals("F", calc.letterGrade(30));
    }

    @Test
    void letterGrade_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(-1));
        assertThrows(IllegalArgumentException.class, () -> calc.letterGrade(101));
    }

    // ---- gpa: яг голчийг шалгана (B1)  ----


    @Test
    void gpa_returnsExactAverage() {
        assertEquals(3.5, calc.gpa(new double[]{95, 85}), 1e-9); // (4+3)/2
        assertEquals(1.5, calc.gpa(new double[]{75, 65}), 1e-9); // (2+1)/2
        assertEquals(0.0, calc.gpa(new double[]{40}), 1e-9);     // F = 0
    }


    @Test
    void gpa_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(null));
        assertThrows(IllegalArgumentException.class, () -> calc.gpa(new double[]{}));
    }

    // ---- scholarship:  яг хувийг шалгана (B1)  ----


    @Test
    void scholarship_returnsExactPercent() {
        assertEquals(100, calc.scholarship(3.9, 16, false));
        assertEquals(70,  calc.scholarship(3.5, 13, false));
        assertEquals(50,  calc.scholarship(3.1, 5, false));
        assertEquals(0,   calc.scholarship(2.0, 1, false));
        assertEquals(0,   calc.scholarship(4.0, 20, true));
    }

    @Test
    void scholarship_invalidInputs_throw() {
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.1, 10, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
    }

        // ================= B2: зааг утгын тестүүд =================

    @Test
    void letterGrade_boundaries() {
        assertEquals("A", calc.letterGrade(100));
        assertEquals("A", calc.letterGrade(90));
        assertEquals("B", calc.letterGrade(89.99));
        assertEquals("B", calc.letterGrade(80));
        assertEquals("C", calc.letterGrade(79.99));
        assertEquals("C", calc.letterGrade(70));
        assertEquals("D", calc.letterGrade(69.99));
        assertEquals("D", calc.letterGrade(60));
        assertEquals("F", calc.letterGrade(59.99));
        assertEquals("F", calc.letterGrade(0));
    }

    @Test
    void gpa_everyLetterGrade() {
        assertEquals(4.0, calc.gpa(new double[]{90}), 1e-9);
        assertEquals(3.0, calc.gpa(new double[]{80}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{70}), 1e-9);
        assertEquals(1.0, calc.gpa(new double[]{60}), 1e-9);
        assertEquals(0.0, calc.gpa(new double[]{59.99}), 1e-9);
        assertEquals(2.0, calc.gpa(new double[]{95, 85, 75, 65, 40}), 1e-9); // (4+3+2+1+0)/5
    }

    @Test
    void scholarship_thresholdBoundaries() {
        // 100%: gpa >= 3.8 ба credits >= 15
        assertEquals(100, calc.scholarship(3.8, 15, false));
        assertEquals(70,  calc.scholarship(3.8, 14, false));
        assertEquals(70,  calc.scholarship(3.79, 15, false));
        // 70%: gpa >= 3.4 ба credits >= 12
        assertEquals(70,  calc.scholarship(3.4, 12, false));
        assertEquals(50,  calc.scholarship(3.4, 11, false));
        assertEquals(50,  calc.scholarship(3.39, 12, false));
        // 50%: gpa >= 3.0
        assertEquals(50,  calc.scholarship(3.0, 0, false));
        assertEquals(0,   calc.scholarship(2.99, 20, false));
    }

    @Test
    void scholarship_violationGivesZero() {
        assertEquals(0,   calc.scholarship(3.9, 16, true));
        assertEquals(100, calc.scholarship(3.9, 16, false));
    }

    @Test
    void scholarship_inputLimits() {
        assertEquals(0,  calc.scholarship(0, 0, false));   // gpa=0, credits=0 хүчинтэй
        assertEquals(50, calc.scholarship(4.0, 0, false)); // gpa=4 хүчинтэй
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(-0.01, 5, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(4.01, 5, false));
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(3.0, -1, false));
        // шалгалт нь violation-аас ӨМНӨ ажиллана
        assertThrows(IllegalArgumentException.class, () -> calc.scholarship(5.0, 10, true));
    }
}
