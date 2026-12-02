
package studentmanager.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import studentmanager.entity.AdvisorClasseSection;

public interface AdvisorClasseSectionRepository
        extends JpaRepository<AdvisorClasseSection, UUID> {
}
