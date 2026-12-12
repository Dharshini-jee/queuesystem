package com.queue.queuesystem.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.queue.queuesystem.entity.ServiceItem;

public interface ServiceItemRepository extends JpaRepository<ServiceItem, Integer>{
	List<ServiceItem> findByBranchId(Integer branchId);


}
