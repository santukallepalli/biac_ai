package com.biac.vehicle.fleet.service;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter; 
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.biac.vehicle.fleet.entity.RouteMaster;
import com.biac.vehicle.fleet.entity.RouteTrans;
import com.biac.vehicle.fleet.model.MRouteListDetails;
import com.biac.vehicle.fleet.model.MRouteMasterDetails;
import com.biac.vehicle.fleet.model.MUnitMaster;
import com.biac.vehicle.fleet.model.PassTabRequest;
import com.biac.vehicle.fleet.repository.RouteMasterRepository;
import com.biac.vehicle.fleet.repository.RouteTransRepository;


@Service
public class RouteTransServiceImpl implements RouteTransService{

	@PersistenceContext
    private EntityManager em;
	
	@Autowired
	private RouteTransRepository rtrRepos;
	
	@Override
	public RouteTrans save(RouteTrans routeMaster) {
		
		LocalDateTime time = LocalDateTime.now(ZoneId.of("GMT+05:30"));	
		 DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");  
		routeMaster.setTransDateTime(time.format(format));
		return rtrRepos.save(routeMaster);
	}
	
	@Override
	public List<RouteTrans> getAll() {
		
		return rtrRepos.findAll();
	}
	
	@Override
	public RouteTrans getById(Long routetransID) {
		
		return rtrRepos.getByrouteransID(routetransID);
	}
	
	@Override
	public List<MRouteMasterDetails> GetRouteMasterDetails(String fromDate,String FromTime,String ToTime,int entry,int Shift) {
		
		List<MRouteMasterDetails> routelst = new ArrayList<MRouteMasterDetails>(); 

		
		 List<MUnitMaster>  results = this.em.createNativeQuery("SELECT distinct og.organization_id as Unit_ID, og.org_code as Unit_Name  FROM biac.organization_tbl og right join biac.route_master_tbl rm on og.organization_id=rm.unid_id  where org_status=1 ", "UnitNameMapping").getResultList();
		 for(MUnitMaster unitmst : results) 
		 {
			  MRouteMasterDetails mm=new MRouteMasterDetails();
			  mm.setUnit_ID(unitmst.getUnit_ID());
			  mm.setUnit_Name(unitmst.getUnit_Name());
			  
			  BigInteger rowCnt= (BigInteger) this.em.createNativeQuery("select count(*)  from route_trans_tbl rt join route_master_tbl rm on rm.route_id=rt.route_id \r\n"
			  		+ " and  rt.trans_datetime like '"+fromDate+"%' and rt.id_reader='"+entry+"' and \r\n"
			  		+ "date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"'\r\n"
			  		+ "and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' \r\n"
			  		+ " and rm.unid_id= "+unitmst.getUnit_ID()+" and rm.is_active=1").getSingleResult();
			  mm.setInRoutes(rowCnt.intValue());
			  BigInteger rowCnt2= (BigInteger) this.em.createNativeQuery("select count(*)  from  route_master_tbl rm where NOT EXISTS\r\n"
			  		+ " ( select 1 from  route_trans_tbl rt  where rt.route_id= rm.route_id and  rt.trans_datetime like '"+fromDate+"%' \r\n"
			  		+ " and rt.id_reader='"+entry+"' and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"'\r\n"
			  		+ "  and date_format(str_to_date(rt.trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"' \r\n"
			  		+ ") and rm.unid_id="+unitmst.getUnit_ID()+" and rm.is_active=1").getSingleResult();
			  mm.setPendingRoutes(rowCnt2.intValue());
			  //List<MRouteListDetails> rt=new ArrayList<MRouteListDetails>();
			  List<MRouteListDetails> ds=this.em.createNativeQuery("SELECT route_id as Route_ID,route_name as Route_Name,'1' as RevisedID ,(select count(*) from revised_routes_tbl where route_id=rm.route_id and revised_date ='"+fromDate+"' and shift_id="+Shift+" and unid_id='"+unitmst.getUnit_ID()+"') as Disb, ((select count(*) from route_trans_tbl where route_id=rm.route_id and  trans_datetime like '"+fromDate+"%' and id_reader='"+entry+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s')>='"+FromTime+"' and date_format(str_to_date(trans_datetime, '%d-%m-%Y %H:%s'), '%H:%s') <= '"+ToTime+"')) as IsIn FROM biac.route_master_tbl rm where rm.unid_id='"+unitmst.getUnit_ID()+"' and rm.is_active=1;", "RouteNameMapping").getResultList();
			  mm.setRouteList(ds);
			  
			 routelst.add(mm);
			
		 }
		 
		
		
		return routelst;
	}
	@Override
	public  List<MRouteListDetails> GetRouteMasterbyUnit(String fromDate,int UnitID,int Shift) {
		
		List<MRouteListDetails> routelst = new ArrayList<MRouteListDetails>(); 

		
		 
			  
			  //List<MRouteListDetails> rt=new ArrayList<MRouteListDetails>();
		routelst = this.em.createNativeQuery("SELECT route_id as Route_ID,route_name as Route_Name, (select revised_id from revised_routes_tbl where route_id=rm.route_id and revised_date ='"+fromDate+"' and shift_id="+Shift+" and unid_id='"+UnitID+"') as RevisedID,(select count(*) from revised_routes_tbl where route_id=rm.route_id and revised_date ='"+fromDate+"' and shift_id="+Shift+" and unid_id='"+UnitID+"') as Disb, '1' as IsIn FROM biac.route_master_tbl rm where rm.unid_id='"+UnitID+"' and rm.is_active=1;", "RouteNameMapping").getResultList();
			
			
		 
		 
		
		
		return routelst;
	}
	

}
