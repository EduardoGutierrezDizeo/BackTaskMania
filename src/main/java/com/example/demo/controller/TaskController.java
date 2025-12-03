package com.example.demo.controller;

import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.export.TaskExcelExporter;
import com.example.demo.export.TaskPDFExporter;
import com.example.demo.model.Task;
import com.example.demo.service.TaskService;
import com.lowagie.text.DocumentException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/task")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // ========== ENDPOINTS ESPECÍFICOS (DEBEN IR PRIMERO) ==========

    @PostMapping
    public TaskResponse crear(@RequestBody TaskRequest request) {
        return service.crear(request);
    }

    @GetMapping
    public List<TaskResponse> Listar() {
        return service.listar();
    }

    // EXPORTACIÓN (específicos)
    @GetMapping("/export/excel")
    public void exportToExcel(HttpServletResponse response) throws IOException {
        System.out.println("Exportando a Excel...");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String currentDateTime = dateFormatter.format(new Date());

        response.setHeader("Content-Disposition",
                "attachment; filename=tareas_excel_" + currentDateTime + ".xlsx");

        List<Task> listTasks = service.listarEntidades();
        System.out.println("Total tareas encontradas: " + listTasks.size());

        TaskExcelExporter exporter = new TaskExcelExporter(listTasks);
        exporter.export(response);
    }

    @GetMapping("/export/pdf")
    public void exportToPDF(HttpServletResponse response) throws DocumentException, IOException {
        System.out.println("Exportando a PDF...");

        response.setContentType("application/pdf");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String currentDateTime = dateFormatter.format(new Date());

        response.setHeader("Content-Disposition",
                "attachment; filename=tareas_pdf_" + currentDateTime + ".pdf");

        List<Task> listTasks = service.listarEntidades();
        System.out.println("Total tareas encontradas: " + listTasks.size());

        TaskPDFExporter exporter = new TaskPDFExporter(listTasks);
        exporter.export(response);
    }

    // Test endpoints
    @GetMapping("/test-simple")
    public String testSimple() {
        return "Test simple funciona - " + new Date();
    }

    @GetMapping("/export/test")
    public String testExportPath() {
        return "Export test funciona - " + new Date();
    }

    // ====== ENDPOINTS CON VARIABLES SIN AMBIGÜEDADES ======

    @GetMapping("/id/{id:[0-9]+}")
    public TaskResponse buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/id/{id:[0-9]+}")
    public TaskResponse actualizar(@PathVariable Long id,
                                   @RequestBody TaskRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/id/{id:[0-9]+}")
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
