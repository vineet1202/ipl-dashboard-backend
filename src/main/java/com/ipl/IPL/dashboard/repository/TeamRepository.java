package com.ipl.IPL.dashboard.repository;

import org.springframework.data.repository.CrudRepository;

import com.ipl.IPL.dashboard.model.Team;

public interface TeamRepository extends CrudRepository<Team, Long>{
	
	Team findByTeamName(String teamName);
}
