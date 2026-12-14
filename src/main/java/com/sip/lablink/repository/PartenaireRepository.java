package com.sip.lablink.repository;

import com.sip.lablink.entities.Partenaire;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PartenaireRepository extends CrudRepository<Partenaire, Long> {

}