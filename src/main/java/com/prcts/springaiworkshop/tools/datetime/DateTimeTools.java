package com.prcts.springaiworkshop.tools.datetime;

import net.time4j.CalendarUnit;
import net.time4j.PlainDate;
import net.time4j.calendar.EthiopianCalendar;
import net.time4j.format.expert.ChronoFormatter;
import net.time4j.format.expert.Iso8601Format;
import net.time4j.format.expert.PatternType;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.text.ParseException;
import java.util.Locale;

public class DateTimeTools {

    @Tool(description = """
        Get the current date and time in the Geez (Ethiopian) calendar.
        Use this as the starting point for any Geez date calculations or conversions.
        """)
    public String getCurrentGeezDateTime() {
        return PlainDate.nowInSystemTime().transform(EthiopianCalendar.axis()).toString();
    }


    @Tool(description = """
        Calculate a future or past Geez date by adding or subtracting days or months from today.
        Use negative values for past dates. Use daysToAdd for day-based calculations and monthsToAdd for month-based calculations.
        Always explain the calculation performed.
        """)
    public String calculateGeezDate(
            @ToolParam(description = "Number of years to add (positive) or subtract (negative) from today, use 0 if not needed") int years,
            @ToolParam(description = "Number of months to add (positive) or subtract (negative) from today, use 0 if not needed") int months,
            @ToolParam(description = "Number of weeks to add (positive) or subtract (negative) from today, use 0 if not needed") int weeks,
            @ToolParam(description = "Number of days to add (positive) or subtract (negative) from today, use 0 if not needed") int days) {
        EthiopianCalendar result = PlainDate.nowInSystemTime()
                .transform(EthiopianCalendar.axis())
                .plus(years, EthiopianCalendar.Unit.YEARS)
                .plus(months, EthiopianCalendar.Unit.MONTHS)
                .plus(weeks, EthiopianCalendar.Unit.WEEKS)
                .plus(days, EthiopianCalendar.Unit.DAYS);
        return result.toString();
    }

    @Tool(description = "Convert a Gregorian date to Geez date")
    public String convertGregorianToGeez(@ToolParam(description = "Gregorian date in yyyy-MM-dd format") String gregorianDate) {
        PlainDate gregorian = PlainDate.parse(gregorianDate, Iso8601Format.EXTENDED_CALENDAR_DATE);
        EthiopianCalendar geez = gregorian.transform(EthiopianCalendar.axis());
        return geez.toString();
    }

    @Tool(description = "Convert a Geez date to Gregorian date")
    public String convertGeezToGregorian(@ToolParam(description = "Geez date in yyyy-MM-dd format") String geezDate) throws ParseException {
        ChronoFormatter<EthiopianCalendar> formatter = ChronoFormatter
                .ofPattern("G-yyyy-MM-dd", PatternType.CLDR_DATE, Locale.US, EthiopianCalendar.axis());
        EthiopianCalendar geez = formatter.parse(geezDate);
        PlainDate gregorian = geez.transform(PlainDate.axis());
        return gregorian.toString();
    }

    @Tool(description = """
        Calculate a Gregorian calendar date based on the current date and a user request.
        Supports relative expressions like 'tomorrow', 'next week', 'in 30 days', 'last Monday', 'yesterday'.
        Always fetch the current date first, perform the calculation, and include a brief explanation of the calculation.
        """)
    public String calculateGregorianDate(@ToolParam(description = "Number of days to add (positive) or subtract (negative) from today") int days) {
        return PlainDate.nowInSystemTime()
                .plus(days, CalendarUnit.DAYS)
                .toString();
    }


}
