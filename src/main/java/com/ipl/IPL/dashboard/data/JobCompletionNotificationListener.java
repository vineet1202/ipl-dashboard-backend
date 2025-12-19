package com.ipl.IPL.dashboard.data;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.listener.JobExecutionListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.DataClassRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.ipl.IPL.dashboard.model.Match;
import com.ipl.IPL.dashboard.model.Team;

import jakarta.persistence.EntityManager;

@Component
public class JobCompletionNotificationListener implements JobExecutionListener {

  private static final Logger log = LoggerFactory.getLogger(JobCompletionNotificationListener.class);

  private final EntityManager entityManager;

  public JobCompletionNotificationListener(EntityManager entityManager) {
    this.entityManager = entityManager;
  }

  @Override
  @Transactional
  public void afterJob(JobExecution jobExecution) {
    if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
      log.info("!!! JOB FINISHED! Time to verify the results");

//      jdbcTemplate
//          .query("SELECT team1, team2, date FROM match",
//        		  (rs, row) -> "Team 1 " + rs.getString(1) + "Team 2 " + rs.getString(2) + " Date " + rs.getString(3))
//          .forEach(str -> System.out.println(str));
      
      	
      //create team instances
      
      Map<String, Team> teamData = new HashMap<>();
      
      //how many times team in team1 plays against some team
      entityManager.createQuery("select m.team1, count(*) from Match m group by  m.team1 ", Object[].class)
      .getResultList()
      .stream()
      .map(e -> new Team((String)e[0], (long) e[1]))
      .forEach(team -> teamData.put(team.getTeamName(), team));
      
      
      //how many times the same team as above plays as team2 , add both to setTotalMatches
      entityManager.createQuery("select m.team2, count(*) from Match m group by m.team2", Object[].class)
      .getResultList()
      .stream()
      .forEach(e -> {
    	  Team team = teamData.get((String)e[0]);	
    	  team.setTotalMatches(team.getTotalMatches() + (long)e[1]);
      });
      
      entityManager.createQuery("select m.matchWinner, count(*) from Match m group by m.matchWinner", Object[].class)
      .getResultList()
      .stream()
      .forEach(e -> {
    	  Team team = teamData.get((String)e[0]);
    	  if(team!=null) team.setTotalWins((long)e[1]);
      });
      
      teamData.values().forEach(team -> entityManager.persist(team));
      teamData.values().forEach(team -> System.out.println(team));
  
      
    }
  }
}
