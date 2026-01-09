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

import com.globits.dto.DistrictDTO;
import com.globits.service.DistrictService;

@RestController
@RequestMapping("/api/v1/district")
public class DistrictController {
    @Autowired
    private DistrictService districtService;

    @PostMapping("/create")
    public ResponseEntity<DistrictDTO> createDistrict(@RequestBody DistrictDTO districtDTO) {
        return ResponseEntity.ok(districtService.createDistrict(districtDTO));
    }

    @GetMapping
    public ResponseEntity<List<DistrictDTO>> getAllDistrict() {
        return ResponseEntity.ok(districtService.getAllDistricts());
    }

    @PutMapping("/{id}")
    public ResponseEntity<DistrictDTO> updateDistrict(@PathVariable Long id, @RequestBody DistrictDTO districtDTO) {
        try {
            return ResponseEntity.ok(districtService.updateDistrict(id, districtDTO));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDistrict(@PathVariable Long id) {
        try {
            districtService.deleteDistrict(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/by-province/{provinceId}")
    public ResponseEntity<List<DistrictDTO>> getDistrictsByProvinceId(@PathVariable Long provinceId) {
        try {
            return ResponseEntity.ok(districtService.getDistrictsByProvinceId(provinceId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // API Thêm mới Huyện cùng với các Xã
    @PostMapping("/with-communes")
    public ResponseEntity<DistrictDTO> createDistrictWithCommunes(@RequestBody DistrictDTO districtDTO) {
        return ResponseEntity.ok(districtService.createDistrictWithCommunes(districtDTO));
    }
    
    // API Cập nhật Huyện cùng với các Xã
    @PutMapping("/{id}/with-communes")
    public ResponseEntity<DistrictDTO> updateDistrictWithCommunes(@PathVariable Long id, @RequestBody DistrictDTO districtDTO) {
        try {
            return ResponseEntity.ok(districtService.updateDistrictWithCommunes(id, districtDTO));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null); 
        }
    }
}
