package vn.moc.orderapi;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MenuService {

    private final MenuRepository repository;

    public MenuService(MenuRepository repository) {
        this.repository = repository;
    }

    public List<MenuItem> listAll() {
        return repository.findAll();
    }

    public Optional<MenuItem> find(long id) {
        return repository.findById(id);
    }

    public MenuItem create(String name, long price, String description) {
        return repository.save(new MenuItem(name, price, description));
    }

    // No save call: inside a transaction, Hibernate sees the object changed and writes it on commit.
    @Transactional
    public Optional<MenuItem> update(long id, String name, long price) {
        Optional<MenuItem> item = repository.findById(id);
        item.ifPresent(m -> m.changeNameAndPrice(name, price));
        return item;
    }

    public boolean delete(long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
