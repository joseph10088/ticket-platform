package it.openfiber.ticket_platform.api;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import it.openfiber.ticket_platform.model.Ticket;
import it.openfiber.ticket_platform.repository.TicketRepository;

@RestController
@RequestMapping("/api/tickets")
public class TicketApiController {

    @Autowired
    private TicketRepository ticketRepository;

    @GetMapping
    public List<Ticket> getAll() {
        return ticketRepository.findAll();
    }

    @GetMapping("/category/{id}")
    public List<Ticket> getByCategory(@PathVariable Integer id) {
        return ticketRepository.findByCategoryId(id);
    }

    @GetMapping("/state/{state}")
    public List<Ticket> getByState(@PathVariable String state) {
        return ticketRepository.findByState(state);
    }
}