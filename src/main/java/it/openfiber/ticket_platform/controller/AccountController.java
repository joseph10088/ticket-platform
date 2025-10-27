package it.openfiber.ticket_platform.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import it.openfiber.ticket_platform.model.Account;
import it.openfiber.ticket_platform.repository.AccountRepository;
import it.openfiber.ticket_platform.repository.TicketRepository;

import org.springframework.web.bind.annotation.RequestBody;



@Controller
@RequestMapping("/account")
public class AccountController {

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    TicketRepository ticketRepository;

@PostMapping("/updateAvailability/{id}")
public String updateAvailability(@PathVariable("id") Integer id,
                                 @RequestParam("availability") boolean availability,
                                 RedirectAttributes redirectAttributes) {

    Account account = accountRepository.findById(id).get();

    boolean hasActiveTickets = ticketRepository.existsByAccountAndStateIn(
        account, List.of("Da Fare", "In Corso")
    );

    if (availability == false && hasActiveTickets) {
        redirectAttributes.addFlashAttribute("errorMessage",
                "Non puoi impostare 'Non Attivo' finché hai ticket 'Da Fare' o 'In Corso'.");
        return "redirect:/ticket";
    }

    account.setAvailability(availability);
    accountRepository.save(account);

    return "redirect:/ticket";
}
    
    
}
