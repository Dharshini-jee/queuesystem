package com.queue.queuesystem.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.queue.queuesystem.entity.Category;
public interface CategoryRepository extends JpaRepository<Category , Integer>{

}
