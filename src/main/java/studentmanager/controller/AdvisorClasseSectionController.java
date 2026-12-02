
package studentmanager.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import studentmanager.entity.AdvisorClasseSection;
import studentmanager.service.AdvisorClasseSectionService;

@RestController
@RequestMapping("/api/advisor-classe-sections")
@CrossOrigin(origins = "*")
public class AdvisorClasseSectionController {

    private final AdvisorClasseSectionService service;

    public AdvisorClasseSectionController(
            AdvisorClasseSectionService service) {
        this.service = service;
    }

    // 1. GET: Lấy danh sách
    @GetMapping
    public List<AdvisorClasseSection> getAll() {
        return service.getAll();
    }

    // 2. GET: Chi tiết theo ID
    @GetMapping("/{id}")
    public AdvisorClasseSection getById(@PathVariable UUID id) {
        return service.getById(id);
    }

    // 3. POST: Thêm mới
    @PostMapping
    public ResponseEntity<AdvisorClasseSection> create(
            @RequestBody AdvisorClasseSection item) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.create(item));
    }

    // 4. PUT: Cập nhật
    @PutMapping("/{id}")
    public AdvisorClasseSection update(
            @PathVariable UUID id,
            @RequestBody AdvisorClasseSection item) {
        return service.update(id, item);
    }

    // 5. DELETE: Xóa mềm
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID deletedBy) {
        service.delete(id, deletedBy);
        return ResponseEntity.noContent().build();
    }

    // 6. PATCH: Cập nhật một phần
    @PatchMapping("/{id}")
    public AdvisorClasseSection patch(
            @PathVariable UUID id,
            @RequestBody Map<String, Object> data) {
        return service.patch(id, data);
    }

    // 7. POST: Thêm hàng loạt
    @PostMapping("/bulk")
    public ResponseEntity<List<AdvisorClasseSection>> createBulk(
            @RequestBody List<AdvisorClasseSection> items) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createBulk(items));
    }

    // 8. GET: Tìm kiếm theo nhiều điều kiện
    @GetMapping("/search")
    public List<AdvisorClasseSection> search(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) UUID classId,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to) {
        return service.search(employeeId, classId, isActive, from, to);
    }

    // 9. GET: Danh sách theo giảng viên
    @GetMapping("/employee/{employeeId}")
    public List<AdvisorClasseSection> byEmployee(
            @PathVariable UUID employeeId) {
        return service.byEmployee(employeeId);
    }

    // 10. GET: Phân công hoạt động của giảng viên
    @GetMapping("/employee/{employeeId}/active")
    public List<AdvisorClasseSection> activeByEmployee(
            @PathVariable UUID employeeId) {
        return service.activeByEmployee(employeeId);
    }

    // 11. GET: Lịch sử của giảng viên
    @GetMapping("/employee/{employeeId}/history")
    public List<AdvisorClasseSection> historyByEmployee(
            @PathVariable UUID employeeId) {
        return service.historyByEmployee(employeeId);
    }

    // 12. GET: Đếm phân công của giảng viên
    @GetMapping("/employee/{employeeId}/count")
    public Map<String, Object> countByEmployee(
            @PathVariable UUID employeeId) {
        return Map.of("employeeId", employeeId,
                "count", service.countByEmployee(employeeId));
    }

    // 13. GET: Phân công hiện tại của giảng viên
    @GetMapping("/employee/{employeeId}/current")
    public List<AdvisorClasseSection> currentByEmployee(
            @PathVariable UUID employeeId) {
        return service.currentByEmployee(employeeId);
    }

    // 14. GET: Dòng thời gian của giảng viên
    @GetMapping("/employee/{employeeId}/timeline")
    public List<AdvisorClasseSection> timelineByEmployee(
            @PathVariable UUID employeeId) {
        return service.timelineByEmployee(employeeId);
    }

    // 15. GET: Danh sách theo lớp
    @GetMapping("/class/{classId}")
    public List<AdvisorClasseSection> byClass(
            @PathVariable UUID classId) {
        return service.byClass(classId);
    }

    // 16. GET: Phân công hiện tại của lớp
    @GetMapping("/class/{classId}/current")
    public List<AdvisorClasseSection> currentByClass(
            @PathVariable UUID classId) {
        return service.currentByClass(classId);
    }

    // 17. GET: Lịch sử phân công của lớp
    @GetMapping("/class/{classId}/history")
    public List<AdvisorClasseSection> historyByClass(
            @PathVariable UUID classId) {
        return service.historyByClass(classId);
    }

    // 18. GET: Đếm phân công của lớp
    @GetMapping("/class/{classId}/count")
    public Map<String, Object> countByClass(
            @PathVariable UUID classId) {
        return Map.of("classId", classId,
                "count", service.countByClass(classId));
    }

    // 19. GET: Kiểm tra lớp có phân công hiện tại
    @GetMapping("/class/{classId}/active")
    public Map<String, Object> activeByClass(
            @PathVariable UUID classId) {
        return Map.of("classId", classId,
                "hasActiveAssignment", service.activeByClass(classId));
    }

    // 20. GET: Dòng thời gian của lớp
    @GetMapping("/class/{classId}/timeline")
    public List<AdvisorClasseSection> timelineByClass(
            @PathVariable UUID classId) {
        return service.timelineByClass(classId);
    }

    // 21. POST: Phân công CVHT cho lớp
    @PostMapping("/assign")
    public ResponseEntity<AdvisorClasseSection> assign(
            @RequestBody Map<String, String> data) {
        UUID employeeId = UUID.fromString(data.get("employeeId"));
        UUID classId = UUID.fromString(data.get("studentClasseId"));
        LocalDate startDate = data.get("startDate") == null
                ? null : LocalDate.parse(data.get("startDate"));
        UUID createdBy = data.get("createdBy") == null
                ? null : UUID.fromString(data.get("createdBy"));

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.assign(employeeId, classId,
                        startDate, createdBy));
    }

    // 22. PUT: Kết thúc phân công
    @PutMapping("/{id}/end")
    public AdvisorClasseSection end(
            @PathVariable UUID id,
            @RequestBody(required = false) Map<String, String> data) {
        LocalDate endDate = data == null || data.get("endDate") == null
                ? null : LocalDate.parse(data.get("endDate"));
        UUID updatedBy = data == null || data.get("updatedBy") == null
                ? null : UUID.fromString(data.get("updatedBy"));

        return service.end(id, endDate, updatedBy);
    }

    // 23. PUT: Kích hoạt lại
    @PutMapping("/{id}/reactivate")
    public AdvisorClasseSection reactivate(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID updatedBy) {
        return service.reactivate(id, updatedBy);
    }

    // 24. POST: Chuyển sang giảng viên mới
    @PostMapping("/{id}/transfer")
    public AdvisorClasseSection transfer(
            @PathVariable UUID id,
            @RequestBody Map<String, String> data) {
        UUID newEmployeeId =
                UUID.fromString(data.get("newEmployeeId"));
        LocalDate startDate = data.get("startDate") == null
                ? null : LocalDate.parse(data.get("startDate"));
        UUID updatedBy = data.get("updatedBy") == null
                ? null : UUID.fromString(data.get("updatedBy"));

        return service.transfer(id, newEmployeeId, startDate, updatedBy);
    }

    // 25. POST: Chuyển phân công sang lớp khác
    @PostMapping("/{id}/change-class")
    public AdvisorClasseSection changeClass(
            @PathVariable UUID id,
            @RequestBody Map<String, String> data) {
        UUID newClassId = UUID.fromString(data.get("newClassId"));
        UUID updatedBy = data.get("updatedBy") == null
                ? null : UUID.fromString(data.get("updatedBy"));

        return service.changeClass(id, newClassId, updatedBy);
    }

    // 26. GET: Kiểm tra trùng lịch theo lớp
    @GetMapping("/check-conflict")
    public Map<String, Object> checkConflict(
            @RequestParam UUID classId,
            @RequestParam LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) UUID excludeId) {
        boolean conflict = service.checkConflict(
                classId, startDate, endDate, excludeId);
        return Map.of("classId", classId,
                "conflict", conflict);
    }

    // 27. GET: Thống kê tổng quan
    @GetMapping("/statistics")
    public Map<String, Object> statistics() {
        return service.statistics();
    }

    // 28. GET: Thống kê theo giảng viên
    @GetMapping("/statistics/by-employee")
    public List<Map<String, Object>> statisticsByEmployee() {
        return service.statisticsByEmployee();
    }

    // 29. GET: Thống kê theo lớp
    @GetMapping("/statistics/by-class")
    public List<Map<String, Object>> statisticsByClass() {
        return service.statisticsByClass();
    }

    // 30. GET: Danh sách đã xóa mềm
    @GetMapping("/deleted")
    public List<AdvisorClasseSection> deletedRecords() {
        return service.deletedRecords();
    }

    // 31. PUT: Khôi phục bản ghi đã xóa mềm
    @PutMapping("/{id}/restore")
    public AdvisorClasseSection restore(
            @PathVariable UUID id,
            @RequestParam(required = false) UUID updatedBy) {
        return service.restore(id, updatedBy);
    }
}
