package com.example.demo.controller;

import com.example.demo.dto.TaskRequest;
import com.example.demo.dto.TaskResponse;
import com.example.demo.export.TaskExcelExporter;
import com.example.demo.export.TaskPDFExporter;
import com.example.demo.model.Task;
import com.example.demo.service.TaskService;
import com.lowagie.text.DocumentException;
import jakarta.servlet.http.HttpServletResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.Parameter;

import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/task")
@Tag(name = "Task Controller", description = "CRUD y exportación de tareas")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    // ========== ENDPOINTS ESPECÍFICOS ==========

    @PostMapping
    @Operation(summary = "Crear una tarea", description = "Crea una nueva tarea y la retorna")
    @ApiResponse(responseCode = "200", description = "Tarea creada exitosamente")
    public TaskResponse crear(@RequestBody TaskRequest request) {
        return service.crear(request);
    }

    @GetMapping
    @Operation(summary = "Listar tareas", description = "Retorna todas las tareas registradas")
    public List<TaskResponse> Listar() {
        return service.listar();
    }

    // EXPORTACIÓN (específicos)
    @GetMapping("/export/excel")
    @Operation(summary = "Exportar tareas a Excel", description = "Descarga un archivo XLSX con todas las tareas")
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
    @Operation(summary = "Exportar tareas a PDF", description = "Descarga un archivo PDF con todas las tareas")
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

    // ====== ENDPOINTS CON VARIABLES ======

    @GetMapping("/id/{id:[0-9]+}")
    @Operation(summary = "Buscar tarea por ID", description = "Retorna una tarea según su ID")
    public TaskResponse buscarPorId(
            @Parameter(description = "ID numérico de la tarea", example = "1")
            @PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/id/{id:[0-9]+}")
    @Operation(summary = "Actualizar una tarea", description = "Actualiza una tarea existente")
    public TaskResponse actualizar(
            @Parameter(description = "ID de la tarea a actualizar", example = "1")
            @PathVariable Long id,
            @RequestBody TaskRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/id/{id:[0-9]+}")
    @Operation(summary = "Eliminar una tarea", description = "Elimina una tarea mediante su ID")
    @ApiResponse(responseCode = "200", description = "Tarea eliminada exitosamente")
    public void eliminar(
            @Parameter(description = "ID de la tarea a eliminar", example = "1")
            @PathVariable Long id) {
        service.eliminar(id);
    }
}
