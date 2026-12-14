package com.sip.lablink.repository;

import com.sip.lablink.entities.ProjetRecherche;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjetRechercheRepository extends CrudRepository<ProjetRecherche, Long> {
    List<ProjetRecherche> findByPartenaireId(Long partenaireId);
}