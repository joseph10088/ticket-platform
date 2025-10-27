package it.openfiber.ticket_platform.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import it.openfiber.ticket_platform.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer>{

}
