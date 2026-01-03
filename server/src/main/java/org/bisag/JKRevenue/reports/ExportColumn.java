package org.bisag.JKRevenue.reports;

import java.util.function.Function;

public record ExportColumn<T>(
    String topHeader,
    String midHeader,
    String bottomHeader,
    Function<T, String> valueGetter
) {}