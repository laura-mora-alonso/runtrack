package es.lauramora.runtrack
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class TrainingTest {
    @Test fun paceAndTotals() {
        val a=Run("a",LocalDate.of(2026,12,1),5.0,30.0)
        val b=Run("b",LocalDate.of(2026,12,2),10.0,55.0)
        assertEquals("5:40",Training.summary(listOf(a,b)).pace)
        assertEquals(15.0,Training.summary(listOf(a,b)).km,0.001)
        assertEquals("—",Training.summary(emptyList()).pace)
    }
    @Test fun validation() {
        assertTrue(Training.valid(5.0,30.0))
        assertFalse(Training.valid(0.0,30.0))
        assertFalse(Training.valid(Double.NaN,30.0))
        assertFalse(Training.valid(5.0,-1.0))
    }
    @Test fun countdown() {
        assertEquals(1L,Training.daysUntil(LocalDate.of(2027,4,3)))
        assertEquals(0L,Training.daysUntil(LocalDate.of(2027,4,5)))
    }
}
