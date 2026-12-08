package auca.example.electronic_device_repair_management_syste.controller;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import auca.example.electronic_device_repair_management_syste.model.RepairOrder;
import auca.example.electronic_device_repair_management_syste.model.RepairStatus;
import auca.example.electronic_device_repair_management_syste.model.SparePart;
import auca.example.electronic_device_repair_management_syste.service.SparePartService;
import auca.example.electronic_device_repair_management_syste.service.RepairOrderService;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/spare-parts")
public class SparePartController {
    private final SparePartService sparePartService;
    private final RepairOrderService repairOrderService;

    public SparePartController(
            SparePartService sparePartService,
            RepairOrderService repairOrderService) {
        this.sparePartService = sparePartService;
        this.repairOrderService = repairOrderService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> saveSparePart(
            @RequestParam UUID repairOrderId,
            @RequestBody SparePart sparePart) {

        Optional<RepairOrder> existingRepairOrder = repairOrderService.findById(repairOrderId);

        if (existingRepairOrder.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Repair order not found");
        }

        RepairOrder repairOrder = existingRepairOrder.get();

        if (repairOrder.getStatus() != RepairStatus.FIXED) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Spare parts can only be added to FIXED repair orders");
        }

        sparePart.setRepairOrder(repairOrder);

        SparePart saved = sparePartService.saveSparePart(sparePart);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<SparePart> getAllSpareParts() {
        return sparePartService.getAllSpareParts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SparePart> getSparePartById(
            @PathVariable UUID id) {
        SparePart sparePart = sparePartService.getSparePartById(id);

        if (sparePart == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(sparePart);
    }

    @GetMapping("/customer/{customerCode}")
    public List<SparePart> getSparePartsByCustomerCode(
            @PathVariable String customerCode) {
        return sparePartService.getSparePartsByCustomerCode(customerCode);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteSparePart(@PathVariable UUID id) {
        sparePartService.deleteSparePart(id);
        return ResponseEntity.noContent().build();
    }
}
