package com.qa.data;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public final class ExcelDataProvider {
    private static final String WORKBOOK_RESOURCE = "/testdata/login-data.xlsx";
    private static final String SHEET_NAME = "LoginScenarios";

    private ExcelDataProvider() {}

    public static Object[][] readScenario(String scenario, String... requestedColumns) throws IOException {
        Objects.requireNonNull(scenario, "scenario");
        Objects.requireNonNull(requestedColumns, "requestedColumns");
        if (scenario.isBlank() || requestedColumns.length == 0) {
            throw new IllegalArgumentException("Scenario and requested columns are required");
        }

        try (InputStream input = ExcelDataProvider.class.getResourceAsStream(WORKBOOK_RESOURCE)) {
            if (input == null) {
                throw new IOException("Excel test data not found: " + WORKBOOK_RESOURCE);
            }

            try (Workbook workbook = WorkbookFactory.create(input)) {
                Sheet sheet = workbook.getSheet(SHEET_NAME);
                if (sheet == null) {
                    throw new IOException("Worksheet not found: " + SHEET_NAME);
                }

                DataFormatter formatter = new DataFormatter();
                Map<String, Integer> columnIndexes = getColumnIndexes(sheet.getRow(0), formatter);
                int scenarioColumn = getColumnIndex(columnIndexes, "scenario");
                int[] requestedIndexes = new int[requestedColumns.length];
                for (int index = 0; index < requestedColumns.length; index++) {
                    requestedIndexes[index] =
                            getColumnIndex(columnIndexes, requestedColumns[index]);
                }

                List<Object[]> data = new ArrayList<>();
                for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                    Row row = sheet.getRow(rowIndex);
                    if (row == null
                            || !scenario.equalsIgnoreCase(
                                    formatter.formatCellValue(row.getCell(scenarioColumn)).trim())) {
                        continue;
                    }

                    Object[] values = new Object[requestedIndexes.length];
                    for (int column = 0; column < requestedIndexes.length; column++) {
                        values[column] = formatter.formatCellValue(
                                row.getCell(
                                        requestedIndexes[column],
                                        Row.MissingCellPolicy.RETURN_BLANK_AS_NULL)).trim();
                        if (((String) values[column]).isEmpty()) {
                            throw new IOException(
                                    "Missing test data in column '"
                                            + requestedColumns[column]
                                            + "' at Excel row "
                                            + (rowIndex + 1));
                        }
                    }
                    data.add(values);
                }

                if (data.isEmpty()) {
                    throw new IOException("No Excel test data found for scenario: " + scenario);
                }
                return data.toArray(Object[][]::new);
            }
        }
    }

    private static Map<String, Integer> getColumnIndexes(Row header, DataFormatter formatter)
            throws IOException {
        if (header == null) {
            throw new IOException("Excel test data has no header row");
        }

        Map<String, Integer> indexes = new HashMap<>();
        for (int column = 0; column < header.getLastCellNum(); column++) {
            String name = formatter.formatCellValue(header.getCell(column)).trim();
            if (!name.isEmpty()) {
                String normalizedName = name.toLowerCase(Locale.ROOT);
                if (indexes.putIfAbsent(normalizedName, column) != null) {
                    throw new IOException("Duplicate Excel column: " + name);
                }
            }
        }
        return indexes;
    }

    private static int getColumnIndex(Map<String, Integer> indexes, String columnName)
            throws IOException {
        Integer index = indexes.get(columnName.toLowerCase(Locale.ROOT));
        if (index == null) {
            throw new IOException("Required Excel column not found: " + columnName);
        }
        return index;
    }
}
