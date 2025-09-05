package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Enum.FactoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface DataFactoryRepository extends JpaRepository<DataFactory, String> {
    Optional<DataFactory> findByIdAndType(String id, String type);

    Optional<DataFactory> findById(String id);

    // Tìm 1 phần tử theo id và factoryType (nếu cần dùng đơn lẻ)
    Optional<DataFactory> findByIdAndFactoryType(String id, FactoryType factoryType);

    // Batch fetch theo danh sách id + factoryType (dùng cho saveAll ở service)
    List<DataFactory> findAllByIdInAndFactoryType(Collection<String> ids, FactoryType factoryType);

}
