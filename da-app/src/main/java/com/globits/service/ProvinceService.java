package com.globits.service;

import com.globits.dto.ProvinceDTO;
import com.globits.dto.DistrictDTO;
import com.globits.dto.CommuneDTO;
import com.globits.entity.Province;
import com.globits.entity.District;
import com.globits.entity.Commune;
import com.globits.repository.ProvinceRepository;
import com.globits.repository.DistrictRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProvinceService {

    @Autowired
    private ProvinceRepository provinceRepository;

    @Autowired
    private DistrictRepository districtRepository;

    // create
    public ProvinceDTO createProvince(ProvinceDTO provinceDTO) {
        Province province = new Province();
        province.setCode(provinceDTO.getCode());
        province.setName(provinceDTO.getName());
        
        Province savedProvince = provinceRepository.save(province);
        return convertToDto(savedProvince);
    }

    // read
    public List<ProvinceDTO> getAllProvinces() {
        return provinceRepository.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    // update
    public ProvinceDTO updateProvince(Long id, ProvinceDTO provinceDTO) {
        // Tìm tỉnh đã tồn tại
        Province existingProvince = provinceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Province not found with id: " + id));

        // Cập nhật thông tin
        existingProvince.setCode(provinceDTO.getCode());
        existingProvince.setName(provinceDTO.getName());

        Province updatedProvince = provinceRepository.save(existingProvince);
        return convertToDto(updatedProvince);
    }

    // delete
    public void deleteProvince(Long id) {
        if (!provinceRepository.existsById(id)) {
            throw new RuntimeException("Province not found with id: " + id);
        }
        provinceRepository.deleteById(id);
    }
    
    // thêm tỉnh và các huyện mới cùng lúc
    @Transactional // Đảm bảo toàn vẹn dữ liệu
    public ProvinceDTO createProvinceWithDistricts(ProvinceDTO provinceDTO) {
        // chuyển đổi ProvinceDTO thành Province Entity
        Province province = new Province();
        province.setCode(provinceDTO.getCode());
        province.setName(provinceDTO.getName());

        // chuyển đổi List<DistrictDTO> thành Set<District>
        if (provinceDTO.getDistricts() != null && !provinceDTO.getDistricts().isEmpty()) {
            provinceDTO.getDistricts().forEach(districtDTO -> {
                District district = new District();
                district.setCode(districtDTO.getCode());
                district.setName(districtDTO.getName());
                district.setProvince(province); // 4. Thiết lập mối quan hệ 2 chiều
                province.getDistricts().add(district);
            });
        }
        
        // lưu Province, Hibernate sẽ tự động lưu các District nhờ cascade
        Province savedProvince = provinceRepository.save(province);
        
        // chuyển đổi kết quả về DTO để trả về
        return convertToDtoWithDistricts(savedProvince);
    }
    
    // === sửa tỉnh và các huyện đã tồn tại cùng lúc ===
    @Transactional
    public ProvinceDTO updateProvinceWithDistricts(Long provinceId, ProvinceDTO provinceDTO) {
        // tìm Province cha
        Province existingProvince = provinceRepository.findById(provinceId)
            .orElseThrow(() -> new RuntimeException("Province not found"));
            
        // cập nhật thông tin của Province
        existingProvince.setCode(provinceDTO.getCode());
        existingProvince.setName(provinceDTO.getName());

        // cập nhật các Huyện con
        if (provinceDTO.getDistricts() != null) {
            provinceDTO.getDistricts().forEach(districtDTO -> {
                if (districtDTO.getId() == null) {
                    throw new RuntimeException("District ID is required for update.");
                }
                
                District existingDistrict = districtRepository.findById(districtDTO.getId())
                    .orElseThrow(() -> new RuntimeException("District not found: " + districtDTO.getId()));

                // đảm bảo huyện này thuộc đúng tỉnh đang sửa
                if (!existingDistrict.getProvince().getId().equals(existingProvince.getId())) {
                    throw new RuntimeException("District " + existingDistrict.getId() + " does not belong to province " + existingProvince.getId());
                }
                
                // cập nhật thông tin huyện
                existingDistrict.setCode(districtDTO.getCode());
                existingDistrict.setName(districtDTO.getName());
                
                // Không cần gọi districtRepository.save() ở đây vì existingDistrict là một đối tượng được quản lý (managed entity)
                // Mọi thay đổi trên nó sẽ tự động được lưu khi transaction commit
            });
        }
        
        Province savedProvince = provinceRepository.save(existingProvince);
        return convertToDtoWithDistricts(savedProvince);
    }
    
    // helper method
    private ProvinceDTO convertToDto(Province province) {
        ProvinceDTO dto = new ProvinceDTO();
        dto.setId(province.getId());
        dto.setCode(province.getCode());
        dto.setName(province.getName());
        return dto;
    }

    // Helper method để chuyển đổi có kèm district
    private ProvinceDTO convertToDtoWithDistricts(Province province) {
        ProvinceDTO dto = new ProvinceDTO();
        dto.setId(province.getId());
        dto.setCode(province.getCode());
        dto.setName(province.getName());
        if(province.getDistricts() != null) {
            dto.setDistricts(
                province.getDistricts().stream().map(district -> {
                    DistrictDTO districtDTO = new DistrictDTO();
                    districtDTO.setId(district.getId());
                    districtDTO.setCode(district.getCode());
                    districtDTO.setName(district.getName());
                    return districtDTO;
                }).collect(Collectors.toList())
            );
        }
        return dto;
    }

    // thêm mới đồng thời tỉnh, huyện và xã
    @Transactional // Đảm bảo toàn vẹn dữ liệu cho cấu trúc 3 cấp
    public ProvinceDTO createFullProvince(ProvinceDTO provinceDTO) {
        // tạo và lưu Province
        Province province = new Province();
        province.setCode(provinceDTO.getCode());
        province.setName(provinceDTO.getName());

        // duyệt qua danh sách DistrictDTO để tạo các District Entity
        if (provinceDTO.getDistricts() != null && !provinceDTO.getDistricts().isEmpty()) {
            provinceDTO.getDistricts().forEach(districtDTO -> {
                District district = new District();
                district.setCode(districtDTO.getCode());
                district.setName(districtDTO.getName());
                
                // thiết lập quan hệ District -> Province
                district.setProvince(province);

                // duyệt qua danh sách CommuneDTO để tạo các Commune Entity
                if (districtDTO.getCommunes() != null && !districtDTO.getCommunes().isEmpty()) {
                    districtDTO.getCommunes().forEach(communeDTO -> {
                        Commune commune = new Commune();
                        commune.setCode(communeDTO.getCode());
                        commune.setName(communeDTO.getName());

                        // thiết lập quan hệ Commune -> District
                        commune.setDistrict(district);
                        
                        // thêm Commune vào tập hợp của District
                        district.getCommunes().add(commune);
                    });
                }
                
                // thêm District vào tập hợp của Province
                province.getDistricts().add(district);
            });
        }

        // lưu Province. Cascade sẽ lo phần còn lại.
        Province savedProvince = provinceRepository.save(province);
        
        // chuyển đổi kết quả về DTO để trả về
        return convertFullProvinceToDto(savedProvince);
    }
    
    // helper method để chuyển đổi cấu trúc 3 cấp
    private ProvinceDTO convertFullProvinceToDto(Province province) {
        ProvinceDTO dto = new ProvinceDTO();
        dto.setId(province.getId());
        dto.setCode(province.getCode());
        dto.setName(province.getName());
        
        if(province.getDistricts() != null) {
            dto.setDistricts(
                province.getDistricts().stream().map(district -> {
                    DistrictDTO districtDTO = new DistrictDTO();
                    districtDTO.setId(district.getId());
                    districtDTO.setCode(district.getCode());
                    districtDTO.setName(district.getName());
                    
                    if(district.getCommunes() != null) {
                        districtDTO.setCommunes(
                            district.getCommunes().stream().map(commune -> {
                                CommuneDTO communeDTO = new CommuneDTO();
                                communeDTO.setId(commune.getId());
                                communeDTO.setCode(commune.getCode());
                                communeDTO.setName(commune.getName());
                                return communeDTO;
                            }).collect(Collectors.toList())
                        );
                    }
                    return districtDTO;
                }).collect(Collectors.toList())
            );
        }
        return dto;
    }
}
