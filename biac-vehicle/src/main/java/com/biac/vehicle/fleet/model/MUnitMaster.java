package com.biac.vehicle.fleet.model;

public class MUnitMaster {

   



	private long Unit_ID;
	
	
	private String  Unit_Name;
	
	
	
	
	




	public long getUnit_ID() {
			return Unit_ID;
		}




		public void setUnit_ID(long unit_ID) {
			Unit_ID = unit_ID;
		}




		public String getUnit_Name() {
			return Unit_Name;
		}




		public void setUnit_Name(String unit_Name) {
			Unit_Name = unit_Name;
		}

	
	


	public MUnitMaster(long unit_ID, String unit_Name) {
		super();
		Unit_ID = unit_ID;
		Unit_Name = unit_Name;
		
	}
}
