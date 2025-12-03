package com.example.demo.export;

import com.example.demo.model.Task;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TaskExcelExporter {

    private final XSSFWorkbook workbook;
    private Sheet sheet;
    private final List<Task> taskList;

    private static final String[] HEADERS = {"ID", "Nombre", "Descripción", "Estado"};

    public TaskExcelExporter(List<Task> taskList) {
        this.taskList = taskList;
        this.workbook = new XSSFWorkbook();
    }

    private CellStyle getHeaderStyle() {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.MEDIUM);
        style.setBorderTop(BorderStyle.MEDIUM);
        style.setBorderLeft(BorderStyle.MEDIUM);
        style.setBorderRight(BorderStyle.MEDIUM);
        return style;
    }

    private CellStyle getTitleStyle() {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 18);
        style.setFont(font);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }

    private void writeHeader() {
        sheet = workbook.createSheet("Tareas");

        // Título
        Row titleRow = sheet.createRow(0);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue("REPORTE DE TAREAS - TaskMania");
        titleCell.setCellStyle(getTitleStyle());
        sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, HEADERS.length - 1));

        // Fecha
        Row dateRow = sheet.createRow(1);
        Cell dateCell = dateRow.createCell(0);
        dateCell.setCellValue("Fecha: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));

        // Cabecera de tabla
        Row headerRow = sheet.createRow(3);
        for (int col = 0; col < HEADERS.length; col++) {
            Cell cell = headerRow.createCell(col);
            cell.setCellValue(HEADERS[col]);
            cell.setCellStyle(getHeaderStyle());
        }
    }

    private void writeDataLines() {
        int rowCount = 4;

        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);

        for (Task task : taskList) {
            Row row = sheet.createRow(rowCount++);

            // ID
            Cell idCell = row.createCell(0);
            idCell.setCellValue(task.getId());
            idCell.setCellStyle(style);

            // Nombre
            Cell nombreCell = row.createCell(1);
            nombreCell.setCellValue(task.getNombre());
            nombreCell.setCellStyle(style);

            // Descripción
            Cell descCell = row.createCell(2);
            descCell.setCellValue(task.getDescripcion());
            descCell.setCellStyle(style);

            // Estado
            Cell estadoCell = row.createCell(3);
            estadoCell.setCellValue(task.isEstado() ? "Completada" : "Pendiente");
            estadoCell.setCellStyle(style);
        }

        // Autoajustar columnas
        for (int i = 0; i < HEADERS.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    public void export(HttpServletResponse response) throws IOException {
        try {
            writeHeader();
            writeDataLines();

            ServletOutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            workbook.close();
            outputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Error al generar Excel: " + e.getMessage());
        }
    }
}