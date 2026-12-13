package vn.moc.orderapi;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import vn.moc.orderapi.dto.DtoMapper;
import vn.moc.orderapi.dto.MenuItemResponse;
import vn.moc.orderapi.dto.ItemRequest;
import vn.moc.orderapi.errors.NotFoundException;

@RestController
public class MenuController {

    private final MenuService service;
    private final DtoMapper dto;

    public MenuController(MenuService service, DtoMapper dto) {
        this.service = service;
        this.dto = dto;
    }

    @GetMapping("/menu")
    public List<MenuItemResponse> list() {
        return service.listAll().stream().map(dto::toResponse).toList();
    }

    @GetMapping("/menu/{id}")
    public ResponseEntity<MenuItemResponse> get(@PathVariable long id) {
        return service.find(id)
                .map(dto::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new NotFoundException("item", id));
    }

    // @Valid: check the constraints in ItemRequest before entering the method; if wrong return 400 without touching the database.
    @ApiResponse(responseCode = "201", description = "Item added")
    @PostMapping("/menu")
    public ResponseEntity<MenuItemResponse> create(@Valid @RequestBody ItemRequest item) {
        MenuItem created = service.create(item.name(), item.price(), item.description());
        return ResponseEntity.created(URI.create("/menu/" + created.getId())).body(dto.toResponse(created));
    }

    @PutMapping("/menu/{id}")
    public ResponseEntity<MenuItemResponse> update(@PathVariable long id, @Valid @RequestBody ItemRequest item) {
        return service.update(id, item.name(), item.price())
                .map(dto::toResponse)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new NotFoundException("item", id));
    }

    @DeleteMapping("/menu/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        if (service.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        throw new NotFoundException("item", id);
    }
}
