package vn.moc.orderapi;

import org.springframework.data.jpa.repository.JpaRepository;

// Only an interface is declared: Spring Data JPA generates the implementing class when the application runs.
// findAll, findById, save, deleteById, existsById... all come ready-made from JpaRepository.
public interface MenuRepository extends JpaRepository<MenuItem, Long> {
}
