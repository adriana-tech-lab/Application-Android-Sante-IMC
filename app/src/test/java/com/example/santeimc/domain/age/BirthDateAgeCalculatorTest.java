package com.example.santeimc.domain.age;

import org.junit.Test;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;

public class BirthDateAgeCalculatorTest {

    private static final TimeZone DOUALA =
            TimeZone.getTimeZone("Africa/Douala");

    private Calendar date(int year, int month, int day) {
        Calendar calendar = new GregorianCalendar(DOUALA);
        calendar.clear();
        calendar.set(year, month - 1, day, 12, 0, 0);
        return calendar;
    }

    @Test
    public void shouldCalculateYearsMonthsAndDays() {
        BirthDateAgeCalculator.Age age =
                BirthDateAgeCalculator.calculate(
                        10, 3, 2000,
                        date(2026, 12, 10).getTime()
                );

        assertEquals(26, age.getYears());
        assertEquals(9, age.getMonths());
        assertEquals(0, age.getDays());
    }

    @Test
    public void shouldCalculateAgeUnderOneYear() {
        BirthDateAgeCalculator.Age age =
                BirthDateAgeCalculator.calculate(
                        1, 12, 2026,
                        date(2026, 12, 10).getTime()
                );

        assertEquals(0, age.getYears());
        assertEquals(0, age.getMonths());
        assertEquals(9, age.getDays());
    }

    @Test
    public void shouldAcceptLeapDayBirthDate() {
        BirthDateAgeCalculator.Age age =
                BirthDateAgeCalculator.calculate(
                        29, 2, 2024,
                        date(2025, 2, 28).getTime()
                );

        assertEquals(1, age.getYears());
        assertEquals(0, age.getMonths());
        assertEquals(0, age.getDays());
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectImpossibleDate() {
        BirthDateAgeCalculator.calculate(
                31, 2, 2000,
                date(2026, 12, 10).getTime()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectFutureDate() {
        BirthDateAgeCalculator.calculate(
                11, 12, 2026,
                date(2026, 12, 10).getTime()
        );
    }

    @Test(expected = IllegalArgumentException.class)
    public void shouldRejectAgeAbove200Years() {
        BirthDateAgeCalculator.calculate(
                9, 12, 1826,
                date(2026, 12, 10).getTime()
        );
    }
}