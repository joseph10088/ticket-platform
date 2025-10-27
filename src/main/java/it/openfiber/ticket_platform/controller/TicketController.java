package it.openfiber.ticket_platform.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import it.openfiber.ticket_platform.model.Account;
import it.openfiber.ticket_platform.model.Note;
import it.openfiber.ticket_platform.model.Ticket;
import it.openfiber.ticket_platform.repository.AccountRepository;
import it.openfiber.ticket_platform.repository.CategoryRepository;
import it.openfiber.ticket_platform.repository.NoteRepository;
import it.openfiber.ticket_platform.repository.TicketRepository;
import jakarta.validation.Valid;





@Controller
@RequestMapping("/ticket")
public class TicketController {

    @Autowired
    TicketRepository ticketRepository;

    @Autowired
    AccountRepository accountRepository;

    @Autowired
    CategoryRepository categoryRepository;

    @Autowired
    NoteRepository noteRepository;

    @GetMapping
    public String home(Model model, Authentication auth) {
        String accountMail = auth.getName();
        Account account = accountRepository.findByMail(accountMail).get();

        boolean isAdmin = false;
        for (int i = 0; i < account.getRoles().size(); i++) {
            if (account.getRoles().get(i).getName().equals("ADMIN")) {
                isAdmin = true;
                break;
            }
        }

        List<Ticket> tickets;

        if (isAdmin) {
            tickets = ticketRepository.findAll();
        } else {
            tickets = ticketRepository.findByAccount(account);
        }

        model.addAttribute("account", account);
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("ticket", tickets);
        return "/ticket/index";
    }

@GetMapping("/search")
public String search(@RequestParam("keywords") String keywords, Model model, Authentication auth) {

    String accountMail = auth.getName();
    Account account = accountRepository.findByMail(accountMail).get();

    boolean isAdmin = false;
    for (int i = 0; i < account.getRoles().size(); i++) {
        if (account.getRoles().get(i).getName().equals("ADMIN")) {
            isAdmin = true;
            break;
        }
    }

    List<Ticket> tickets;

    if (isAdmin) {
        tickets = ticketRepository.findByNameContainingIgnoreCase(keywords);
    } else {
        tickets = ticketRepository.findByAccountAndNameContainingIgnoreCase(account, keywords);
    }

    model.addAttribute("account", account);
    model.addAttribute("isAdmin", isAdmin);
    model.addAttribute("ticket", tickets);

    return "/ticket/index";
}
    
    @GetMapping("/create/ticket")
    public String getCreateTicket(Model model) {
        Ticket ticket = new Ticket();
        ticket.getNotes().add(new Note());
        model.addAttribute("ticket" , ticket);
        model.addAttribute("account", accountRepository.findAllOperatorsActive());
        model.addAttribute("category", categoryRepository.findAll());
        return "/ticket/create";
    }

    @PostMapping("/create/ticket")
    public String createTicket(@Valid @ModelAttribute("ticket") Ticket ticket, BindingResult bindingResult, Model model) {

        if (ticket.getAccount() == null || ticket.getAccount().getId() == null) {
            bindingResult.rejectValue("account.id", "error", "Seleziona un account!");
        } else if (accountRepository.findById(ticket.getAccount().getId()).isEmpty()) {
            bindingResult.rejectValue("account.id", "error", "L’account selezionato non esiste!");
        }

        if (ticket.getCategory() == null || ticket.getCategory().getId() == null) {
            bindingResult.rejectValue("category.id", "error", "Seleziona una categoria!");
        } else if (categoryRepository.findById(ticket.getCategory().getId()).isEmpty()) {
            bindingResult.rejectValue("category.id", "error", "La categoria selezionata non esiste!");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("account", accountRepository.findAllOperatorsActive());
            model.addAttribute("category", categoryRepository.findAll());
            return "/ticket/create";
        }

        ticket.setAccount(accountRepository.findById(ticket.getAccount().getId()).get());
        ticket.setCategory(categoryRepository.findById(ticket.getCategory().getId()).get());

        Ticket savedTicket = ticketRepository.save(ticket);

        Note note = ticket.getNotes().get(0);
        if(note.getContent() == null || note.getContent().isBlank()){
            ticket.getNotes().clear();
        } else {
            note.setTicket(savedTicket);
            note.setAuthor(savedTicket.getAccount());
            note.setDate(LocalDate.now());
            noteRepository.save(note);
        }
        return "redirect:/ticket";
    }

    @GetMapping("/details/{id}")
    public String getDetails(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("ticket", ticketRepository.findById(id).get());
        return "/ticket/details";
    }

    @PostMapping("/addNote/{id}")
    public String addNote(@PathVariable("id") Integer id, @RequestParam(name="content",required=false) String content) {

        Ticket ticketFind = ticketRepository.findById(id).get();

        Note note = new Note();
        note.setContent(content);
        note.setTicket(ticketFind);
        note.setAuthor(ticketFind.getAccount());
        note.setDate(LocalDate.now());

        noteRepository.save(note);

        return "redirect:/ticket/details/" + id;
    }

    @PostMapping("/updateState/{id}")
    public String postMethodName(@PathVariable("id") Integer id, @RequestParam("state") String state) {
        Ticket ticketFind = ticketRepository.findById(id).get();
        ticketFind.setState(state);
        ticketRepository.save(ticketFind);
        return "redirect:/ticket/details/" + id;
    }
    
    
    @PostMapping("/delete/{id}")
    public String deleteTicket(@PathVariable("id") Integer id){
        Ticket ticket = ticketRepository.findById(id).get();
        noteRepository.deleteAll(ticket.getNotes());
        ticketRepository.deleteById(id);
        return "redirect:/ticket";
    }
    
    
}
