package com.marlonb.simple_middleware.elements;

import com.marlonb.simple_middleware.model.ProcessedData;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.batch.item.ItemReader;

import java.io.*;

/*
    Use to read or extract data from Excel document
 */
@Slf4j
public class ExcelItemReader implements ItemReader<ProcessedData> {

    private final String filePath;
    private final Workbook workbook;
    private final Sheet sheet;
    private int currentRow = 1; // Starting point of the Excel Sheet
    private final int lastRow;

    // Constructor: Defining blueprint to read/parse the Excel document
    public ExcelItemReader(String filePath) {
        this.filePath = filePath;

        // Process: Referring attributes to Excel Objects
        try {
            // Instantiating FileStream object
            FileInputStream fileInput = new FileInputStream(filePath);

            this.workbook = new XSSFWorkbook(fileInput);
            this.sheet = workbook.getSheetAt(0);
            this.lastRow = sheet.getLastRowNum();

            log.info("Excel file loaded: {} rows found", lastRow);

        } catch (IOException e) {
            log.error("Failed to load Excel file: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public ProcessedData read() throws Exception {

        // Process: Checks if there are data by examining current and last row
        if (currentRow > lastRow) {
            workbook.close();
            return null;
        }

        // Process: Read all data by row incrementally
        Row row = sheet.getRow(currentRow++);

        // Process: Skip empty row
        if (row == null) {
            return read();
        }

        // Process: Allowing modification of attribute values
        // with instantiating entity (ProcessedData)
        ProcessedData data = new ProcessedData();
        data.setMarketShareId(getCellValueAsLong(row.getCell(0)));
        data.setBranch(getCellValueAsString(row.getCell(1)));
        data.setIndividualSkuNo(getCellValueAsLong(row.getCell(2)));
        data.setBarcode(getCellValueAsLong(row.getCell(3)));
        data.setBrand(getCellValueAsString(row.getCell(4)));
        data.setItemGroup(getCellValueAsString(row.getCell(5)));
        data.setItemDescription(getCellValueAsString(row.getCell(6)));

        log.info("Read row {}: {}", currentRow - 1, data.getMarketShareId());
        return data;
    }

    // Helper: If cells exists, makes cell value automatically  a string data type
    private static String getCellValueAsString(Cell cell) {

        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((int) cell.getNumericCellValue());
            default -> null;
        };
    }

    // Helper: If cells exists, makes cell value automatically  a long data type
    private static Long getCellValueAsLong(Cell cell) {

        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case STRING -> Long.parseLong(cell.getStringCellValue());
            case NUMERIC -> (long) cell.getNumericCellValue();
            default -> null;
        };
    }
}
