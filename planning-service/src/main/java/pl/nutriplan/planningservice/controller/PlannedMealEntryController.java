package pl.nutriplan.planningservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.nutriplan.planningservice.dto.PlannedDaySummaryResponse;
import pl.nutriplan.planningservice.dto.PlannedMealEntryRequest;
import pl.nutriplan.planningservice.dto.PlannedMealEntryResponse;
import pl.nutriplan.planningservice.dto.ShoppingListItemResponse;
import pl.nutriplan.planningservice.service.PlannedMealEntryService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/planned-meals")
public class PlannedMealEntryController {

    private final PlannedMealEntryService plannedMealEntryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PlannedMealEntryResponse create(
            @Valid
            @RequestBody PlannedMealEntryRequest plannedMealEntryRequest) {
        return plannedMealEntryService.createEntry(plannedMealEntryRequest);
    }

    @GetMapping
    public List<PlannedMealEntryResponse> findAll(
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return plannedMealEntryService.listAll(date);
    }

    @GetMapping("/summary")
    public PlannedDaySummaryResponse getSummary(
            @RequestParam("date")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    ) {
        return plannedMealEntryService.getSummary(date);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEntry(
            @PathVariable("id") UUID entryId) {
        plannedMealEntryService.deleteEntry(entryId);
    }

    @PutMapping("/{id}")
    public PlannedMealEntryResponse updateEntry(
            @PathVariable("id") UUID id,
            @Valid @RequestBody PlannedMealEntryRequest plannedMealEntryRequest) {
        return plannedMealEntryService.updateEntry(id, plannedMealEntryRequest);
    }

    @GetMapping("/range")
    public List<PlannedMealEntryResponse> findAllByDate(
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return plannedMealEntryService.listAllByUserIdAndDate(from, to);
    }

    @GetMapping("/shopping-list")
    public List<ShoppingListItemResponse> getShoppingList(
            @RequestParam("from")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam("to")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return plannedMealEntryService.getShoppingListItem(from, to);
    }

    @GetMapping("/{entryId}")
    public PlannedMealEntryResponse getEntry(
            @PathVariable("entryId") UUID entryId) {
        return plannedMealEntryService.getPlannedMealEntry(entryId);
    }
}
