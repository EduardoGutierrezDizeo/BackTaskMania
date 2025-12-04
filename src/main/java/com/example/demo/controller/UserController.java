package com.example.demo.controller;

import com.example.demo.dto.UserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.export.UserExcelExporter;
import com.example.demo.export.UserPDFExporter;
import com.example.demo.model.User;
import com.example.demo.service.UserService;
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
@RequestMapping("/user")
@Tag(name = "User Controller", description = "CRUD y exportación de usuarios")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // ========== ENDPOINTS ESPECÍFICOS ==========

    @PostMapping
    @Operation(summary = "Crear un usuario", description = "Crea un nuevo usuario y lo retorna")
    @ApiResponse(responseCode = "200", description = "Usuario creado exitosamente")
    public UserResponse crear(@RequestBody UserRequest request) {
        return service.crear(request);
    }

    @GetMapping
    @Operation(summary = "Listar usuarios", description = "Retorna todos los usuarios registrados")
    public List<UserResponse> Listar() {
        return service.listar();
    }

    @PostMapping("/auth/login")
    @Operation(summary = "Login de usuario", description = "Autentica un usuario con email y contraseña")
    @ApiResponse(responseCode = "200", description = "Login exitoso")
    public UserResponse login(@RequestBody UserRequest request) {
        return service.login(request.getEmail(), request.getPassword());
    }

    // EXPORTACIÓN (específicos)
    @GetMapping("/export/excel")
    @Operation(summary = "Exportar usuarios a Excel", description = "Descarga un archivo XLSX con todos los usuarios")
    public void exportToExcel(HttpServletResponse response) throws IOException {
        System.out.println("Exportando usuarios a Excel...");

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String currentDateTime = dateFormatter.format(new Date());

        response.setHeader("Content-Disposition",
                "attachment; filename=usuarios_excel_" + currentDateTime + ".xlsx");

        List<User> listUsers = service.listarEntidades();
        System.out.println("Total usuarios encontrados: " + listUsers.size());

        UserExcelExporter exporter = new UserExcelExporter(listUsers);
        exporter.export(response);
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "Exportar usuarios a PDF", description = "Descarga un archivo PDF con todos los usuarios")
    public void exportToPDF(HttpServletResponse response) throws DocumentException, IOException {
        System.out.println("Exportando usuarios a PDF...");

        response.setContentType("application/pdf");
        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss");
        String currentDateTime = dateFormatter.format(new Date());

        response.setHeader("Content-Disposition",
                "attachment; filename=usuarios_pdf_" + currentDateTime + ".pdf");

        List<User> listUsers = service.listarEntidades();
        System.out.println("Total usuarios encontrados: " + listUsers.size());

        UserPDFExporter exporter = new UserPDFExporter(listUsers);
        exporter.export(response);
    }

    // ====== ENDPOINTS CON VARIABLES ======

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuario por ID", description = "Retorna un usuario según su ID")
    public UserResponse buscarPorId(
            @Parameter(description = "ID numérico del usuario", example = "1")
            @PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un usuario", description = "Actualiza un usuario existente")
    public UserResponse actualizar(
            @Parameter(description = "ID del usuario a actualizar", example = "1")
            @PathVariable Long id,
            @RequestBody UserRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un usuario", description = "Elimina un usuario mediante su ID")
    @ApiResponse(responseCode = "200", description = "Usuario eliminado exitosamente")
    public void eliminar(
            @Parameter(description = "ID del usuario a eliminar", example = "1")
            @PathVariable Long id) {
        service.eliminar(id);
    }
}