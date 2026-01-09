package com.globits.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.globits.dto.CommuneDTO;
import com.globits.service.CommuneService;

@RestController
@RequestMapping("/api/v1/commune")
public class CommuneController {
    @Autowired
    private CommuneService communeService;

    @PostMapping("/create")
    public ResponseEntity<CommuneDTO> createCommune(@RequestBody CommuneDTO communeDTO) {
        return ResponseEntity.ok(communeService.createCommune(communeDTO));
    }

    @GetMapping
    public ResponseEntity<List<CommuneDTO>> getAllCommune() {
        return ResponseEntity.ok(communeService.getAllCommunes());
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommuneDTO> updateCommune(@PathVariable Long id, @RequestBody CommuneDTO communeDTO) {
        try {
            return ResponseEntity.ok(communeService.updateCommune(id, communeDTO));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCommune(@PathVariable Long id) {
        try {
            communeService.deleteCommune(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/by-district/{districtId}")
    public ResponseEntity<List<CommuneDTO>> getCommunesByDistrictId(@PathVariable Long districtId) {
        try {
            return ResponseEntity.ok(communeService.getCommunesByDistrictId(districtId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
