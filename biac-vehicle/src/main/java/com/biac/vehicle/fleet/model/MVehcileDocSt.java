package com.biac.vehicle.fleet.model;

import java.util.List;

public class MVehcileDocSt {
	
	 private int VendorID ;
		
		private String VendorName ;
		
		private List<MVehicleDocumentStatus> VehicleDocumentDetails;

		public List<MVehicleDocumentStatus> getVehicleDocumentDetails() {
			return VehicleDocumentDetails;
		}

		public void setVehicleDocumentDetails(List<MVehicleDocumentStatus> vehicleDocumentDetails) {
			VehicleDocumentDetails = vehicleDocumentDetails;
		}

		
		public int getVendorID() {
			return VendorID;
		}

		public void setVendorID(int vendorID) {
			VendorID = vendorID;
		}

		public String getVendorName() {
			return VendorName;
		}

		public void setVendorName(String vendorName) {
			VendorName = vendorName;
		}

}
