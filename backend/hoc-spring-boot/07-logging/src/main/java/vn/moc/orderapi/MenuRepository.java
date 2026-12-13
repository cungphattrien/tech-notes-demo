package vn.moc.orderapi;

import java.util.List;
import java.util.Optional;

// Where menu data comes from. For now it lives in memory; later it will move to PostgreSQL.
public interface MenuRepository {
    List<MenuItem> findAll();

    Optional<MenuItem> findById(long id);
}
