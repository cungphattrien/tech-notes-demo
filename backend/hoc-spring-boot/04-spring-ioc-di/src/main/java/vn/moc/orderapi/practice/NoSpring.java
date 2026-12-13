package vn.moc.orderapi.practice;

import java.util.List;
import java.util.Optional;
import vn.moc.orderapi.InMemoryMenuRepository;
import vn.moc.orderapi.MenuItem;
import vn.moc.orderapi.MenuRepository;
import vn.moc.orderapi.MenuService;

// Run without Spring: "new" and wire every object by hand, then try swapping in a fake repository.
public class NoSpring {

    public static void main(String[] args) {
        // Wiring by hand: we must know what to create and in which order.
        MenuService realService = new MenuService(new InMemoryMenuRepository());
        System.out.println("Real repository: " + realService.listAll().size() + " items");

        // Because MenuService takes a MenuRepository through its constructor, a fake one can be passed in.
        MenuRepository fakeRepository = new MenuRepository() {
            public List<MenuItem> findAll() {
                return List.of(new MenuItem(99, "Test item", 1000));
            }

            public Optional<MenuItem> findById(long id) {
                return Optional.empty();
            }
        };
        MenuService fakeService = new MenuService(fakeRepository);
        System.out.println("Fake repository: " + fakeService.listAll());
    }
}
