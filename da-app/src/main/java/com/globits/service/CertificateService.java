package com.globits.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.globits.dto.CertificateDTO;
import com.globits.entity.Certificate;
import com.globits.repository.CertificateRepository;

@Service
public class CertificateService {
    @Autowired
    private CertificateRepository certificateRepository;

    // create
    public CertificateDTO createCertificate(CertificateDTO certificateDTO) {
        Certificate certificate = new Certificate();
        certificate.setName(certificateDTO.getName());
        certificate.setCode(certificateDTO.getCode());
        certificate.setValidFrom(certificateDTO.getValidFrom());
        certificate.setValidTo(certificateDTO.getValidTo());
        Certificate savedCertificate = certificateRepository.save(certificate);
        return convertToDto(savedCertificate);
    }

    // read
    public List<CertificateDTO> getAllCertificates() {
        return certificateRepository.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    // update
    public CertificateDTO updateCertificate(Long id, CertificateDTO certificateDTO) {
        Certificate existingCertificate = certificateRepository.findById(id).orElseThrow(() -> new RuntimeException("Certificate not found with id: " + id));
        if (existingCertificate == null) {
            return null;
        }
        existingCertificate.setCode(certificateDTO.getCode());
        existingCertificate.setName(certificateDTO.getName());
        existingCertificate.setValidFrom(certificateDTO.getValidFrom());
        existingCertificate.setValidTo(certificateDTO.getValidTo());
        Certificate updatedCertificate = certificateRepository.save(existingCertificate);
        return convertToDto(updatedCertificate);
    }

    // delete 
    public void deleteCertificate(Long id) {
        if (!certificateRepository.existsById(id)) {
            throw new RuntimeException("Certificate not found with id: " + id);
        }
        certificateRepository.deleteById(id);
    }
    
    private CertificateDTO convertToDto(Certificate certificate) {
        if (certificate == null) {
            return null;
        }
        CertificateDTO dto = new CertificateDTO();
        dto.setId(certificate.getId());
        dto.setName(certificate.getName());
        dto.setCode(certificate.getCode());
        dto.setValidFrom(certificate.getValidFrom());
        dto.setValidTo(certificate.getValidTo());
        return dto;
    }
}
