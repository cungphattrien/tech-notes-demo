package vn.moc.orderapi;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class MenuService {

    private final MenuRepository repository;

    // Constructor injection: Spring sees that a MenuRepository is needed and supplies it.
    public MenuService(MenuRepository repository) {
        this.repository = repository;
    }

    public List<MenuItem> listAll() {
        return repository.findAll();
    }

    public Optional<MenuItem> find(long id) {
        return repository.findById(id);
    }
}
