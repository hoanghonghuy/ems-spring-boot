package com.globits.controller;

import java.util.List;
import java.util.stream.Collectors;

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

import com.globits.dto.CertificateDTO;
import com.globits.dto.CertificateTypeDTO;
import com.globits.service.CertificateService;
import com.globits.repository.CertificateTypeRepository;

@RestController
@RequestMapping("/api/v1/certificate")
public class CertificateController {
    @Autowired
    private CertificateService certificateService;

    @Autowired
    private CertificateTypeRepository certificateTypeRepository;

    @PostMapping("/create")
    public ResponseEntity<CertificateDTO> createCertificate(@RequestBody CertificateDTO certificateDTO) {
        return ResponseEntity.ok(certificateService.createCertificate(certificateDTO));
    }

    @GetMapping
    public ResponseEntity<List<CertificateDTO>> getAllCertificate() {
        return ResponseEntity.ok(certificateService.getAllCertificates());
    }

    @GetMapping("/types")
    public ResponseEntity<List<CertificateTypeDTO>> getAllCertificateTypes() {
        List<CertificateTypeDTO> result = certificateTypeRepository.findAll()
                .stream()
                .map(ct -> new CertificateTypeDTO(ct.getId(), ct.getCode(), ct.getName()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CertificateDTO> updateCertificate(@PathVariable Long id, @RequestBody CertificateDTO certificateDTO) {
        try {
            return ResponseEntity.ok(certificateService.updateCertificate(id, certificateDTO));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCertificate(@PathVariable Long id) {
        try {
            certificateService.deleteCertificate(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
