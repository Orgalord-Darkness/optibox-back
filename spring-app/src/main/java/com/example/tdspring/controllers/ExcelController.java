package com.example.tdspring.controllers;

import com.example.tdspring.dto.CheckRecordDTO;
import com.example.tdspring.dto.MonthlyExcelFileDTO;
import com.example.tdspring.services.ExcelService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.io.FileNotFoundException;
import java.io.IOException;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/excel")
public class ExcelController {

    @Autowired
    private ExcelService excelService;

    @GetMapping("/monthly-files")
    public ResponseEntity<List<MonthlyExcelFileDTO>> getMonthlyFiles() {
        return ResponseEntity.ok(excelService.getMonthlyFiles());
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<Resource> downloadMonthlyExcel(@PathVariable String filename) {
        try {
            Path filePath = excelService.getMonthlyFilePath(filename);
            Resource resource = new UrlResource(filePath.toUri());

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/update-monthly")
    public ResponseEntity<Void> updateMonthlyExcel(@RequestBody CheckRecordDTO checkRecord) {
        excelService.updateMonthlyExcel(checkRecord);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Régénérer la synthèse d'un Excel mensuel",
        description = "Reconstruit les feuilles de synthèse sans ajouter ni modifier les lignes de contrôle."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Fichier reconstruit"),
            @ApiResponse(responseCode = "400", description = "Nom de fichier invalide"),
            @ApiResponse(responseCode = "404", description = "Fichier introuvable"),
            @ApiResponse(responseCode = "500", description = "Erreur pendant la reconstruction")
    })
    @PostMapping("/rebuild-monthly")
    public ResponseEntity<String> rebuildMonthlyExcel(
            @Parameter(
                    description = "Nom du fichier Excel mensuel",
                    example = "Controle_Juin_2026.xlsx"
            )
            @RequestParam(defaultValue = "Controle_Juin_2026.xlsx") String filename
    ) {
        try {
            excelService.regenerateMonthlyExcel(filename);
            return ResponseEntity.ok("Fichier reconstruit : " + filename);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (FileNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur de reconstruction Excel : " + e.getMessage());
        }
    }

}
