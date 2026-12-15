package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.RouteMaster;

import com.biac.vehicle.fleet.repository.RouteMasterRepository;


@Service
public class RouteServiceImpl implements RouteService{

	@Autowired
	private RouteMasterRepository rTMRepos;
	
	@Override
	public RouteMaster save(RouteMaster routeMaster) {
		
		return rTMRepos.save(routeMaster);
	}
	
	@Override
	public List<RouteMaster> getAll() {
		
		return rTMRepos.findAll();
	}
	
	@Override
	public RouteMaster getById(Long routeID) {
		
		return rTMRepos.getByrouteID(routeID);
	}

}
