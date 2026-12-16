package com.example.santeimc.domain.age;

import com.example.santeimc.core.constants.AppConstants;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.TimeZone;

public final class BirthDateAgeCalculator {

    private static final TimeZone DOUALA_TIME_ZONE =
            TimeZone.getTimeZone("Africa/Douala");

    private BirthDateAgeCalculator() {
    }

    public static Age calculate(
            int day,
            int month,
            int year,
            Date referenceDate
    ) {
        if (referenceDate == null) {
            throw new IllegalArgumentException(
                    "La date de référence est obligatoire."
            );
        }

        Calendar birth = new GregorianCalendar(DOUALA_TIME_ZONE);
        birth.clear();
        birth.setLenient(false);
        birth.set(year, month - 1, day, 0, 0, 0);

        try {
            birth.getTime();
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "La date de naissance est invalide."
            );
        }

        Calendar reference = new GregorianCalendar(DOUALA_TIME_ZONE);
        reference.setTime(referenceDate);
        normalize(reference);

        if (birth.after(reference)) {
            throw new IllegalArgumentException(
                    "La date de naissance ne peut pas être dans le futur."
            );
        }

        Calendar oldestAllowed = (Calendar) reference.clone();
        oldestAllowed.add(Calendar.YEAR, -AppConstants.MAX_AGE_YEARS);

        if (birth.before(oldestAllowed)) {
            throw new IllegalArgumentException(
                    "Âge maximal autorisé : "
                            + AppConstants.MAX_AGE_YEARS + " ans."
            );
        }

        Calendar cursor = (Calendar) birth.clone();

        int years = reference.get(Calendar.YEAR)
                - cursor.get(Calendar.YEAR);

        cursor.add(Calendar.YEAR, years);

        if (cursor.after(reference)) {
            years--;
            cursor = (Calendar) birth.clone();
            cursor.add(Calendar.YEAR, years);
        }

        int months =
                (reference.get(Calendar.YEAR) - cursor.get(Calendar.YEAR))
                        * 12
                        + reference.get(Calendar.MONTH)
                        - cursor.get(Calendar.MONTH);

        cursor.add(Calendar.MONTH, months);

        if (cursor.after(reference)) {
            months--;
            cursor = (Calendar) birth.clone();
            cursor.add(Calendar.YEAR, years);
            cursor.add(Calendar.MONTH, months);
        }

        int days = 0;

        while (cursor.before(reference)) {
            cursor.add(Calendar.DAY_OF_MONTH, 1);
            days++;
        }

        return new Age(years, months, days);
    }

    private static void normalize(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    public static final class Age {

        private final int years;
        private final int months;
        private final int days;

        private Age(int years, int months, int days) {
            this.years = years;
            this.months = months;
            this.days = days;
        }

        public int getYears() {
            return years;
        }

        public int getMonths() {
            return months;
        }

        public int getDays() {
            return days;
        }
    }
}
