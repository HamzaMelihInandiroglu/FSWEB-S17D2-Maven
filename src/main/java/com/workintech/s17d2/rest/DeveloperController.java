package com.workintech.s17d2.rest;

import com.workintech.s17d2.model.*;
import com.workintech.s17d2.tax.Taxable;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/developers")
public class DeveloperController {

    public Map<Integer, Developer> developers;
    private Taxable taxable;

    @Autowired
    public DeveloperController(Taxable taxable) {
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        this.developers = new HashMap<>();
    }

    @GetMapping
    public List<Developer> getAll() {
        return new ArrayList<>(developers.values());
    }

    @GetMapping("/{id}")
    public Developer getById(@PathVariable int id) {
        return developers.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Developer save(@RequestBody Developer developer) {
        Developer createdDeveloper = createDeveloperWithTax(developer);
        if (createdDeveloper != null) {
            developers.put(createdDeveloper.getId(), createdDeveloper);
        }
        return createdDeveloper;
    }

    @PutMapping("/{id}")
    public Developer update(@PathVariable int id, @RequestBody Developer developer) {
        developer.setId(id);
        Developer updatedDeveloper = createDeveloperWithTax(developer);
        developers.put(id, updatedDeveloper);
        return developers.get(id);
    }

    @DeleteMapping("/{id}")
    public Developer delete(@PathVariable int id) {
        return developers.remove(id);
    }

    private Developer createDeveloperWithTax(Developer developer) {
        if (developer.getExperience() == Experience.JUNIOR) {
            double netSalary = developer.getSalary() - (developer.getSalary() * taxable.getSimpleTaxRate()) / 100;
            return new JuniorDeveloper(developer.getId(), developer.getName(), netSalary);
        } else if (developer.getExperience() == Experience.MID) {
            double netSalary = developer.getSalary() - (developer.getSalary() * taxable.getMiddleTaxRate()) / 100;
            return new MidDeveloper(developer.getId(), developer.getName(), netSalary);
        } else if (developer.getExperience() == Experience.SENIOR) {
            double netSalary = developer.getSalary() - (developer.getSalary() * taxable.getUpperTaxRate()) / 100;
            return new SeniorDeveloper(developer.getId(), developer.getName(), netSalary);
        }
        return null;
    }
}