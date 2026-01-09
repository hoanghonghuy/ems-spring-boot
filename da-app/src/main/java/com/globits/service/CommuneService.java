package com.globits.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.globits.dto.CommuneDTO;
import com.globits.entity.Commune;
import com.globits.entity.District;
import com.globits.repository.CommuneRepository;
import com.globits.repository.DistrictRepository;
import com.globits.validator.CommuneValidator;

@Service
public class CommuneService {
    @Autowired
    private CommuneRepository communeRepository;

    @Autowired
    private DistrictRepository districtRepository;

    @Autowired
    private CommuneValidator communeValidator;

    // create
    public CommuneDTO createCommune(CommuneDTO communeDTO) {
        communeValidator.validateForCreate(communeDTO.getDistrictId());
        // Tìm District cha
        District district = districtRepository.findById(communeDTO.getDistrictId())
            .orElseThrow(() -> new RuntimeException("District not found"));
            
        Commune commune = new Commune();
        commune.setName(communeDTO.getName());
        commune.setCode(communeDTO.getCode());
        commune.setDistrict(district); // Gán District cha cho Commune
        
        Commune savedCommune = communeRepository.save(commune);
        return convertToDto(savedCommune);
    }

    // read
    public List<CommuneDTO> getAllCommunes() {
        return communeRepository.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    // update
    public CommuneDTO updateCommune(Long id, CommuneDTO communeDTO) {
        Commune existingCommune = communeRepository.findById(id).orElseThrow(() -> new RuntimeException("Commune not found with id: " + id));
        
        existingCommune.setCode(communeDTO.getCode());
        existingCommune.setName(communeDTO.getName());
        
        // cập nhật district nếu districtId được cung cấp.
        if (communeDTO.getDistrictId() != null) {
            District district = districtRepository.findById(communeDTO.getDistrictId())
                .orElseThrow(() -> new RuntimeException("District not found"));
            existingCommune.setDistrict(district);
        }
        
        Commune updatedCommune = communeRepository.save(existingCommune);
        return convertToDto(updatedCommune);
    }

    // delete 
    public void deleteCommune(Long id) {
        if (!communeRepository.existsById(id)) {
            throw new RuntimeException("Commune not found with id: " + id);
        }
        communeRepository.deleteById(id);
    }
    
    // lấy các xã theo id quận
    public List<CommuneDTO> getCommunesByDistrictId(Long districtId) {
        List<Commune> communes = communeRepository.findByDistrictId(districtId);
        return communes.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    
    private CommuneDTO convertToDto(Commune commune) {
        if (commune == null) {
            return null;
        }
        CommuneDTO dto = new CommuneDTO();
        dto.setId(commune.getId());
        dto.setName(commune.getName());
        dto.setCode(commune.getCode());
        if (commune.getDistrict() != null) {
            dto.setDistrictId(commune.getDistrict().getId());
        }
        return dto;
    }
}
