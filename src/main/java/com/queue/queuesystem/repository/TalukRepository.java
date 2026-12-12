package com.queue.queuesystem.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.queue.queuesystem.entity.Taluk;


public interface TalukRepository extends JpaRepository<Taluk, Integer>{
	List<Taluk> findByDistrictId(Integer districtId);

}
