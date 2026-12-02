
package studentmanager.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import studentmanager.entity.AdvisorClasseSection;
import studentmanager.repository.AdvisorClasseSectionRepository;

@Service
public class AdvisorClasseSectionService {

    private final AdvisorClasseSectionRepository repository;

    public AdvisorClasseSectionService(
            AdvisorClasseSectionRepository repository) {
        this.repository = repository;
    }

    private boolean deleted(AdvisorClasseSection x) {
        return x.getDeletedAt() != null;
    }

    private boolean active(AdvisorClasseSection x) {
        return !deleted(x) && Boolean.TRUE.equals(x.getIsActive());
    }

    private boolean current(AdvisorClasseSection x) {
        LocalDate today = LocalDate.now();

        return active(x)
                && (x.getStartDate() == null
                    || !x.getStartDate().isAfter(today))
                && (x.getEndDate() == null
                    || !x.getEndDate().isBefore(today));
    }

    private AdvisorClasseSection requireVisible(UUID id) {
        AdvisorClasseSection x = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy phân công"));

        if (deleted(x)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Phân công đã bị xóa");
        }
        return x;
    }

    private List<AdvisorClasseSection> visible() {
        return repository.findAll().stream()
                .filter(x -> !deleted(x))
                .collect(Collectors.toList());
    }

    private UUID uuidValue(Object value) {
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(value.toString());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "UUID không hợp lệ");
        }
    }

    private LocalDate dateValue(Object value) {
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.toString());
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ngày phải có định dạng yyyy-MM-dd");
        }
    }

    // 1. Lấy danh sách chưa xóa
    public List<AdvisorClasseSection> getAll() {
        return visible();
    }

    // 2. Chi tiết theo ID
    public AdvisorClasseSection getById(UUID id) {
        return requireVisible(id);
    }

    // 3. Thêm mới
    @Transactional
    public AdvisorClasseSection create(AdvisorClasseSection item) {
        item.setId(null);
        item.setCreatedAt(LocalDateTime.now());
        item.setUpdatedAt(null);
        item.setDeletedAt(null);
        item.setDeletedBy(null);

        if (item.getIsActive() == null) {
            item.setIsActive(true);
        }
        return repository.save(item);
    }

    // 4. Cập nhật
    @Transactional
    public AdvisorClasseSection update(
            UUID id, AdvisorClasseSection request) {
        AdvisorClasseSection item = requireVisible(id);

        item.setEmployeeId(request.getEmployeeId());
        item.setStudentClasseId(request.getStudentClasseId());
        item.setStartDate(request.getStartDate());
        item.setEndDate(request.getEndDate());
        item.setUpdatedBy(request.getUpdatedBy());
        item.setIsActive(request.getIsActive());

        return repository.save(item);
    }

    // 5. Xóa mềm
    @Transactional
    public void delete(UUID id, UUID deletedBy) {
        AdvisorClasseSection item = requireVisible(id);
        item.setDeletedAt(LocalDateTime.now());
        item.setDeletedBy(deletedBy);
        item.setIsActive(false);
        repository.save(item);
    }

    // 6. Cập nhật một phần
    @Transactional
    public AdvisorClasseSection patch(
            UUID id, Map<String, Object> data) {
        AdvisorClasseSection x = requireVisible(id);

        if (data.containsKey("employeeId")) {
            x.setEmployeeId(uuidValue(data.get("employeeId")));
        }
        if (data.containsKey("studentClasseId")) {
            x.setStudentClasseId(
                    uuidValue(data.get("studentClasseId")));
        }
        if (data.containsKey("startDate")) {
            x.setStartDate(dateValue(data.get("startDate")));
        }
        if (data.containsKey("endDate")) {
            x.setEndDate(dateValue(data.get("endDate")));
        }
        if (data.containsKey("updatedBy")) {
            x.setUpdatedBy(uuidValue(data.get("updatedBy")));
        }
        if (data.containsKey("isActive")) {
            Object v = data.get("isActive");
            if (!(v instanceof Boolean)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "isActive phải là true hoặc false");
            }
            x.setIsActive((Boolean) v);
        }

        return repository.save(x);
    }

    // 7. Thêm nhiều bản ghi
    @Transactional
    public List<AdvisorClasseSection> createBulk(
            List<AdvisorClasseSection> items) {
        if (items == null || items.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Danh sách không được rỗng");
        }
        if (items.size() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mỗi lần chỉ được thêm tối đa 500 bản ghi");
        }
        items.forEach(x -> {
            x.setId(null);
            x.setCreatedAt(LocalDateTime.now());
            x.setUpdatedAt(null);
            x.setDeletedAt(null);
            x.setDeletedBy(null);
            if (x.getIsActive() == null) x.setIsActive(true);
        });
        return repository.saveAll(items);
    }

    // 8. Tìm kiếm nhiều điều kiện
    public List<AdvisorClasseSection> search(
            UUID employeeId, UUID classId,
            Boolean isActive, LocalDate from, LocalDate to) {
        return visible().stream()
                .filter(x -> employeeId == null
                        || employeeId.equals(x.getEmployeeId()))
                .filter(x -> classId == null
                        || classId.equals(x.getStudentClasseId()))
                .filter(x -> isActive == null
                        || isActive.equals(x.getIsActive()))
                .filter(x -> from == null || (x.getStartDate() != null
                        && !x.getStartDate().isBefore(from)))
                .filter(x -> to == null || (x.getStartDate() != null
                        && !x.getStartDate().isAfter(to)))
                .collect(Collectors.toList());
    }

    // 9. Các phân công theo giảng viên
    public List<AdvisorClasseSection> byEmployee(UUID employeeId) {
        return visible().stream()
                .filter(x -> employeeId.equals(x.getEmployeeId()))
                .collect(Collectors.toList());
    }

    // 10. Các lớp đang hoạt động của giảng viên
    public List<AdvisorClasseSection> activeByEmployee(UUID employeeId) {
        return byEmployee(employeeId).stream()
                .filter(this::active)
                .collect(Collectors.toList());
    }

    // 11. Lịch sử của giảng viên
    public List<AdvisorClasseSection> historyByEmployee(UUID employeeId) {
        return repository.findAll().stream()
                .filter(x -> employeeId.equals(x.getEmployeeId()))
                .sorted(Comparator.comparing(
                        AdvisorClasseSection::getStartDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    // 12. Đếm số phân công của giảng viên
    public long countByEmployee(UUID employeeId) {
        return byEmployee(employeeId).size();
    }

    // 13. Phân công hiện tại của giảng viên
    public List<AdvisorClasseSection> currentByEmployee(UUID employeeId) {
        return byEmployee(employeeId).stream()
                .filter(this::current)
                .collect(Collectors.toList());
    }

    // 14. Dòng thời gian của giảng viên
    public List<AdvisorClasseSection> timelineByEmployee(UUID employeeId) {
        return historyByEmployee(employeeId);
    }

    // 15. Các phân công theo lớp
    public List<AdvisorClasseSection> byClass(UUID classId) {
        return visible().stream()
                .filter(x -> classId.equals(x.getStudentClasseId()))
                .collect(Collectors.toList());
    }

    // 16. CVHT hiện tại của lớp
    public List<AdvisorClasseSection> currentByClass(UUID classId) {
        return byClass(classId).stream()
                .filter(this::current)
                .collect(Collectors.toList());
    }

    // 17. Lịch sử phân công của lớp
    public List<AdvisorClasseSection> historyByClass(UUID classId) {
        return repository.findAll().stream()
                .filter(x -> classId.equals(x.getStudentClasseId()))
                .sorted(Comparator.comparing(
                        AdvisorClasseSection::getStartDate,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    // 18. Đếm số phân công của lớp
    public long countByClass(UUID classId) {
        return byClass(classId).size();
    }

    // 19. Kiểm tra lớp có phân công hoạt động
    public boolean activeByClass(UUID classId) {
        return byClass(classId).stream().anyMatch(this::current);
    }

    // 20. Dòng thời gian của lớp
    public List<AdvisorClasseSection> timelineByClass(UUID classId) {
        return historyByClass(classId);
    }

    // 21. Phân công CVHT
    @Transactional
    public AdvisorClasseSection assign(
            UUID employeeId, UUID classId,
            LocalDate startDate, UUID createdBy) {
        if (employeeId == null || classId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "employeeId và studentClasseId là bắt buộc");
        }

        boolean conflict = byClass(classId).stream()
                .filter(this::current)
                .anyMatch(x -> startDate == null
                        || x.getStartDate() == null
                        || !x.getStartDate().isAfter(startDate));

        if (conflict) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Lớp đã có phân công hiện tại; hãy kết thúc phân công cũ trước");
        }

        AdvisorClasseSection x = new AdvisorClasseSection();
        x.setEmployeeId(employeeId);
        x.setStudentClasseId(classId);
        x.setStartDate(startDate == null ? LocalDate.now() : startDate);
        x.setCreatedBy(createdBy);
        x.setIsActive(true);
        x.setCreatedAt(LocalDateTime.now());
        return repository.save(x);
    }

    // 22. Kết thúc phân công
    @Transactional
    public AdvisorClasseSection end(
            UUID id, LocalDate endDate, UUID updatedBy) {
        AdvisorClasseSection x = requireVisible(id);
        LocalDate effectiveEnd = endDate == null ? LocalDate.now() : endDate;

        if (x.getStartDate() != null
                && effectiveEnd.isBefore(x.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "endDate không được trước startDate");
        }

        x.setEndDate(effectiveEnd);
        x.setIsActive(false);
        x.setUpdatedBy(updatedBy);
        return repository.save(x);
    }

    // 23. Kích hoạt lại phân công
    @Transactional
    public AdvisorClasseSection reactivate(UUID id, UUID updatedBy) {
        AdvisorClasseSection x = requireVisible(id);
        x.setIsActive(true);
        x.setEndDate(null);
        x.setUpdatedBy(updatedBy);
        return repository.save(x);
    }

    // 24. Chuyển CVHT, kết thúc bản ghi cũ và tạo bản ghi mới
    @Transactional
    public AdvisorClasseSection transfer(
            UUID id, UUID newEmployeeId,
            LocalDate startDate, UUID updatedBy) {
        AdvisorClasseSection old = requireVisible(id);
        if (newEmployeeId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "newEmployeeId là bắt buộc");
        }

        LocalDate start = startDate == null ? LocalDate.now() : startDate;
        LocalDate oldEnd = start.minusDays(1);

        if (old.getStartDate() != null
                && oldEnd.isBefore(old.getStartDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ngày chuyển giao không hợp lệ");
        }

        old.setEndDate(oldEnd);
        old.setIsActive(false);
        old.setUpdatedBy(updatedBy);
        repository.save(old);

        AdvisorClasseSection next = new AdvisorClasseSection();
        next.setEmployeeId(newEmployeeId);
        next.setStudentClasseId(old.getStudentClasseId());
        next.setStartDate(start);
        next.setCreatedBy(updatedBy);
        next.setIsActive(true);
        next.setCreatedAt(LocalDateTime.now());
        return repository.save(next);
    }

    // 25. Chuyển phân công sang lớp khác
    @Transactional
    public AdvisorClasseSection changeClass(
            UUID id, UUID newClassId, UUID updatedBy) {
        AdvisorClasseSection x = requireVisible(id);
        if (newClassId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "newClassId là bắt buộc");
        }
        x.setStudentClasseId(newClassId);
        x.setUpdatedBy(updatedBy);
        return repository.save(x);
    }

    // 26. Kiểm tra xung đột phân công theo lớp và khoảng ngày
    public boolean checkConflict(
            UUID classId, LocalDate start, LocalDate end, UUID excludeId) {
        if (classId == null || start == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "classId và startDate là bắt buộc");
        }
        if (end != null && end.isBefore(start)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "endDate không được trước startDate");
        }

        return byClass(classId).stream()
                .filter(this::active)
                .filter(x -> excludeId == null || !excludeId.equals(x.getId()))
                .anyMatch(x -> {
                    LocalDate existingStart = x.getStartDate() == null
                            ? LocalDate.MIN : x.getStartDate();
                    LocalDate existingEnd = x.getEndDate() == null
                            ? LocalDate.MAX : x.getEndDate();
                    LocalDate requestedEnd = end == null
                            ? LocalDate.MAX : end;

                    return !existingStart.isAfter(requestedEnd)
                            && !start.isAfter(existingEnd);
                });
    }

    // 27. Thống kê tổng quan
    public Map<String, Object> statistics() {
        List<AdvisorClasseSection> all = repository.findAll();
        List<AdvisorClasseSection> shown = visible();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalRecords", all.size());
        result.put("notDeleted", shown.size());
        result.put("deleted", all.stream().filter(this::deleted).count());
        result.put("active", shown.stream().filter(this::active).count());
        result.put("current", shown.stream().filter(this::current).count());
        return result;
    }

    // 28. Thống kê theo giảng viên
    public List<Map<String, Object>> statisticsByEmployee() {
        return visible().stream()
                .collect(Collectors.groupingBy(
                        AdvisorClasseSection::getEmployeeId,
                        LinkedHashMap::new,
                        Collectors.toList()))
                .entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("employeeId", e.getKey());
                    m.put("total", e.getValue().size());
                    m.put("active", e.getValue().stream()
                            .filter(this::active).count());
                    m.put("current", e.getValue().stream()
                            .filter(this::current).count());
                    return m;
                })
                .collect(Collectors.toList());
    }

    // 29. Thống kê theo lớp
    public List<Map<String, Object>> statisticsByClass() {
        return visible().stream()
                .collect(Collectors.groupingBy(
                        AdvisorClasseSection::getStudentClasseId,
                        LinkedHashMap::new,
                        Collectors.toList()))
                .entrySet().stream()
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("studentClasseId", e.getKey());
                    m.put("total", e.getValue().size());
                    m.put("active", e.getValue().stream()
                            .filter(this::active).count());
                    m.put("current", e.getValue().stream()
                            .filter(this::current).count());
                    return m;
                })
                .collect(Collectors.toList());
    }

    // 30. Danh sách đã xóa mềm
    public List<AdvisorClasseSection> deletedRecords() {
        return repository.findAll().stream()
                .filter(this::deleted)
                .collect(Collectors.toList());
    }

    // Hỗ trợ khôi phục bản ghi đã xóa
    @Transactional
    public AdvisorClasseSection restore(UUID id, UUID updatedBy) {
        AdvisorClasseSection x = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy phân công"));

        if (!deleted(x)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Bản ghi chưa bị xóa");
        }

        x.setDeletedAt(null);
        x.setDeletedBy(null);
        x.setIsActive(true);
        x.setUpdatedBy(updatedBy);
        return repository.save(x);
    }
}
