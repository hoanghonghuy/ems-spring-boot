package com.globits.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globits.dto.DistrictDTO;
import com.globits.dto.CommuneDTO;
import com.globits.entity.District;
import com.globits.entity.Province;
import com.globits.entity.Commune;
import com.globits.repository.DistrictRepository;
import com.globits.repository.ProvinceRepository;
import com.globits.repository.CommuneRepository;
import com.globits.validator.DistrictValidator;

@Service
public class DistrictService {
    @Autowired
    private DistrictRepository districtRepository;

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private CommuneRepository communeRepository;

    @Autowired
    private DistrictValidator districtValidator;

    // create
    public DistrictDTO createDistrict(DistrictDTO districtDTO) {
        districtValidator.validateForCreate(districtDTO.getProvinceId());
        Province province = provinceRepository.findById(districtDTO.getProvinceId())
            .orElseThrow(() -> new RuntimeException("Province not found"));
            
        District district = new District();
        district.setName(districtDTO.getName());
        district.setCode(districtDTO.getCode());
        district.setProvince(province);
        
        District savedDistrict = districtRepository.save(district);
        return convertToDto(savedDistrict);
    }

    // read
    public List<DistrictDTO> getAllDistricts() {
        return districtRepository.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    // update
    public DistrictDTO updateDistrict(Long id, DistrictDTO districtDTO) {
        District existingDistrict = districtRepository.findById(id).orElseThrow(() -> new RuntimeException("District not found with id: " + id));
        
        existingDistrict.setCode(districtDTO.getCode());
        existingDistrict.setName(districtDTO.getName());
        
        // Cập nhật province nếu provinceId được cung cấp
        if (districtDTO.getProvinceId() != null) {
            Province province = provinceRepository.findById(districtDTO.getProvinceId())
                .orElseThrow(() -> new RuntimeException("Province not found"));
            existingDistrict.setProvince(province);
        }
        
        District updatedDistrict = districtRepository.save(existingDistrict);
        return convertToDto(updatedDistrict);
    }

    // delete 
    public void deleteDistrict(Long id) {
        if (!districtRepository.existsById(id)) {
            throw new RuntimeException("District not found with id: " + id);
        }
        districtRepository.deleteById(id);
    }
    
    // Lấy các districts theo id tỉnh
    public List<DistrictDTO> getDistrictsByProvinceId(Long provinceId) {
        List<District> districts = districtRepository.findByProvinceId(provinceId);
        return districts.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    
    // === thêm huyện và các xã mới cùng lúc ===
    @Transactional
    public DistrictDTO createDistrictWithCommunes(DistrictDTO districtDTO) {
        Province province = provinceRepository.findById(districtDTO.getProvinceId())
            .orElseThrow(() -> new RuntimeException("Province not found"));
            
        District district = new District();
        district.setCode(districtDTO.getCode());
        district.setName(districtDTO.getName());
        district.setProvince(province);

        // Chuyển đổi List<CommuneDTO> thành Set<Commune>
        if (districtDTO.getCommunes() != null && !districtDTO.getCommunes().isEmpty()) {
            districtDTO.getCommunes().forEach(communeDTO -> {
                Commune commune = new Commune();
                commune.setCode(communeDTO.getCode());
                commune.setName(communeDTO.getName());
                commune.setDistrict(district); // thiết lập mối quan hệ 2 chiều
                district.getCommunes().add(commune);
            });
        }
        
        // lưu District, Hibernate sẽ tự động lưu các Commune nhờ cascade
        District savedDistrict = districtRepository.save(district);
        
        // Chuyển đổi kết quả về DTO để trả về
        return convertToDtoWithCommunes(savedDistrict);
    }
    
    // sửa huyện và các xã đã tồn tại cùng lúc
    @Transactional
    public DistrictDTO updateDistrictWithCommunes(Long districtId, DistrictDTO districtDTO) {
        // tìm District cha
        District existingDistrict = districtRepository.findById(districtId)
            .orElseThrow(() -> new RuntimeException("District not found"));
            
        // cập nhật thông tin của District
        existingDistrict.setCode(districtDTO.getCode());
        existingDistrict.setName(districtDTO.getName());
        
        // cập nhật Province nếu provinceId được cung cấp
        if (districtDTO.getProvinceId() != null) {
            Province province = provinceRepository.findById(districtDTO.getProvinceId())
                .orElseThrow(() -> new RuntimeException("Province not found"));
            existingDistrict.setProvince(province);
        }

        // cập nhật các xã con
        if (districtDTO.getCommunes() != null) {
            districtDTO.getCommunes().forEach(communeDTO -> {
                if (communeDTO.getId() == null) {
                    throw new RuntimeException("Commune ID is required for update.");
                }
                
                Commune existingCommune = communeRepository.findById(communeDTO.getId())
                    .orElseThrow(() -> new RuntimeException("Commune not found: " + communeDTO.getId()));

                // đảm bảo xã này thuộc đúng huyện đang sửa
                if (!existingCommune.getDistrict().getId().equals(existingDistrict.getId())) {
                    throw new RuntimeException("Commune " + existingCommune.getId() + " does not belong to district " + existingDistrict.getId());
                }
                
                // cập nhật thông tin xã
                existingCommune.setCode(communeDTO.getCode());
                existingCommune.setName(communeDTO.getName());
                
                // không cần gọi communeRepository.save() vì existingCommune là một đối tượng được quản lý (managed entity)
                // mọi thay đổi trên nó sẽ tự động được lưu khi transaction commit
            });
        }
        
        District savedDistrict = districtRepository.save(existingDistrict);
        return convertToDtoWithCommunes(savedDistrict);
    }
    
    private DistrictDTO convertToDto(District district) {
        if (district == null) {
            return null;
        }
        DistrictDTO dto = new DistrictDTO();
        dto.setId(district.getId());
        dto.setName(district.getName());
        dto.setCode(district.getCode());
        if (district.getProvince() != null) {
            dto.setProvinceId(district.getProvince().getId());
        }
        return dto;
    }

    // helper method để chuyển đổi có kèm communes
    private DistrictDTO convertToDtoWithCommunes(District district) {
        if (district == null) {
            return null;
        }
        DistrictDTO dto = new DistrictDTO();
        dto.setId(district.getId());
        dto.setName(district.getName());
        dto.setCode(district.getCode());
        if (district.getProvince() != null) {
            dto.setProvinceId(district.getProvince().getId());
        }
        if(district.getCommunes() != null) {
            dto.setCommunes(
                district.getCommunes().stream().map(commune -> {
                    CommuneDTO communeDTO = new CommuneDTO();
                    communeDTO.setId(commune.getId());
                    communeDTO.setCode(commune.getCode());
                    communeDTO.setName(commune.getName());
                    if (commune.getDistrict() != null) {
                        communeDTO.setDistrictId(commune.getDistrict().getId());
                    }
                    return communeDTO;
                }).collect(Collectors.toList())
            );
        }
        return dto;
    }
}