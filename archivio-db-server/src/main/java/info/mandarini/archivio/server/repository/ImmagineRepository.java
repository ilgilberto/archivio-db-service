package info.mandarini.archivio.server.repository;

import info.mandarini.archivio.server.entity.ImmagineEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface ImmagineRepository extends JpaRepository<ImmagineEntity, Long>, JpaSpecificationExecutor<ImmagineEntity> {

    @Query("select coalesce(max(i.numberOfRow), 0) + 1 from ImmagineEntity i")
    Integer findNextRowNumber();

    Page<ImmagineEntity> findAllByNumberOfRow(Integer numberOfRow, Pageable pageable);
}
