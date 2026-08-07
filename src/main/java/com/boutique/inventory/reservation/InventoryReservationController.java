package com.boutique.inventory.reservation;
import jakarta.validation.Valid;import org.springframework.http.HttpStatus;import org.springframework.web.bind.annotation.*;import java.util.UUID;
@RestController @RequestMapping("/api/v1/inventory/reservations")
public class InventoryReservationController{
 private final InventoryReservationService service;public InventoryReservationController(InventoryReservationService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public ReservationResponse reserve(@Valid @RequestBody ReservationRequest request){return service.reserve(request);}
 @PostMapping("/orders/{orderId}/commit") @ResponseStatus(HttpStatus.NO_CONTENT) public void commit(@PathVariable UUID orderId){service.commit(orderId);}
 @PostMapping("/orders/{orderId}/release") @ResponseStatus(HttpStatus.NO_CONTENT) public void release(@PathVariable UUID orderId){service.release(orderId);}
 @PostMapping("/orders/{orderId}/compensate") @ResponseStatus(HttpStatus.NO_CONTENT) public void compensate(@PathVariable UUID orderId){service.compensate(orderId);}
}
