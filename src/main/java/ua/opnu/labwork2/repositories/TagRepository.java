package ua.opnu.labwork2.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.opnu.labwork2.Tag;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
}