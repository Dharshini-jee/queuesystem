package com.queue.queuesystem.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.queue.queuesystem.entity.Branch;
public interface BranchRepository extends JpaRepository<Branch, Integer> {
	List<Branch> findByCategoryIdAndTalukIdAndActiveTrue(Integer categoryId, Integer talukId);


}
