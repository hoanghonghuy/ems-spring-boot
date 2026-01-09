package com.globits.repository;

import com.globits.entity.District;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DistrictRepository extends JpaRepository<District, Long>{
    List<District> findByProvinceId(Long provinceId);

    // tìm huyện theo mã code
    // dùng trong chức năng import Excel để ánh xạ mã huyện từ file Excel sang đối tượng District
    Optional<District> findByCode(String code);
}
