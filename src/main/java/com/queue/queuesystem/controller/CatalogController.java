package com.queue.queuesystem.controller;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.queue.queuesystem.entity.Branch;
import com.queue.queuesystem.entity.District;
import com.queue.queuesystem.entity.ServiceItem;
import com.queue.queuesystem.entity.Taluk;
import com.queue.queuesystem.repository.BranchRepository;
import com.queue.queuesystem.repository.DistrictRepository;
import com.queue.queuesystem.repository.ServiceItemRepository;
import com.queue.queuesystem.repository.TalukRepository;

@RestController
@RequestMapping("/api")

public class CatalogController {
	private final DistrictRepository districtRepository;
    private final TalukRepository talukRepository;
    private final BranchRepository branchRepository;
    private final ServiceItemRepository serviceItemRepository;

    public CatalogController(DistrictRepository districtRepository,
                             TalukRepository talukRepository,
                             BranchRepository branchRepository,
                             ServiceItemRepository serviceItemRepository) {
        this.districtRepository = districtRepository;
        this.talukRepository = talukRepository;
        this.branchRepository = branchRepository;
        this.serviceItemRepository = serviceItemRepository;
    }

    @GetMapping("/districts")
    public List<District> districts() {
        return districtRepository.findAll();
    }

    @GetMapping("/districts/{districtId}/taluks")
    public List<Taluk> taluks(@PathVariable Integer districtId) {
        return talukRepository.findByDistrictId(districtId);
    }

    @GetMapping("/branches")
    public List<Branch> branches(@RequestParam Integer category, @RequestParam Integer taluk) {
        return branchRepository.findByCategoryIdAndTalukIdAndActiveTrue(category, taluk);
    }

    @GetMapping("/branches/{branchId}/services")
    public List<ServiceItem> services(@PathVariable Integer branchId) {
        return serviceItemRepository.findByBranchId(branchId);
    }


}
