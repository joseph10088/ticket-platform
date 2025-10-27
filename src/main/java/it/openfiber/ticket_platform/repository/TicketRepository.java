package it.openfiber.ticket_platform.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import it.openfiber.ticket_platform.model.Account;
import it.openfiber.ticket_platform.model.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Integer>{
    
  List<Ticket> findByAccount(Account account);

  boolean existsByAccountAndStateIn(Account account, List<String> states);

  List<Ticket> findByNameContainingIgnoreCase(String name);
  
  List<Ticket> findByAccountAndNameContainingIgnoreCase(Account account, String name);

  List<Ticket> findByCategoryId(Integer id);
  
  List<Ticket> findByState(String state);
}
