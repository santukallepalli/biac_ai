package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.biac.vehicle.fleet.entity.RouteRevised;
import com.biac.vehicle.fleet.repository.RevisedRouteRepository;


@Service
public class RevisedRouteServiceImpl implements RevisedRouteService{

	@Autowired
	private RevisedRouteRepository rTMRepos;
	
	@Override
	public RouteRevised save(RouteRevised routeRevised) {
		
		return rTMRepos.save(routeRevised);
	}
	
	@Override
	public void DeleteRevisedRoutes(Long revisedID){
		
		 rTMRepos.DeleteRevisedRoutes(revisedID);
	}
	
	@Override
	public List<RouteRevised> getAll() {
		
		return rTMRepos.findAll();
	}
	
	@Override
	public RouteRevised getById(Long revisedID) {
		
		return rTMRepos.getByrevisedID(revisedID);
	}

}
