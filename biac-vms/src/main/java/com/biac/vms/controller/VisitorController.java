package com.biac.vms.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.List;

import javax.servlet.ServletContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.biac.vms.entity.Visitor;
import com.biac.vms.entity.VisitorRequest;
import com.biac.vms.model.MVisitorTransaction;
import com.biac.vms.model.MVisitors;
import com.biac.vms.model.ServiceResponse;
import com.biac.vms.model.VisitorDetailsApi;
import com.biac.vms.model.VisitorDetailsVO;
import com.biac.vms.service.VisitorService;



@CrossOrigin(origins ="*", allowedHeaders = "*",maxAge = 3600)
@RestController
@RequestMapping("api/vms/visitor")
public class VisitorController {

	// private static String UPLOADED_FOLDER = "F://temp//";
	@Autowired
	private VisitorService service;
	
	 @Autowired
	 ServletContext context;
		
//	@Autowired
//	private VisitorEnum visitorEnum;
	
	
	
//	@Autowired
//	private VisitingDetailsService dservice;

	@PostMapping("")
	public Visitor save(@RequestBody VisitorRequest visitor) {
		
		return service.saveVisitor(visitor);
	}
	@PostMapping("/saveotherUnit")
	public Visitor saveOtherUnitVisitor(@RequestBody VisitorRequest visitorOtherUnit) {
		
		return service.saveOtherUnitVisitor(visitorOtherUnit);
	}
	@PostMapping("/reassign")
	public Visitor reAssignVisitor(@RequestBody VisitorRequest visitor) {
		return service.reAssignVisitor(visitor);
	
	}

	@GetMapping("/all")
	public List<Visitor> getAllVisitors() {
		return service.getAllVisitors();

	}
	@GetMapping("/VisitorbyUnit")
	public List<Visitor> getAllVisitorsByUnitID(@RequestParam Long unitID) {
		return service.getAllVisitorsByUntID(unitID);

	}
	
	@PostMapping("/visitorsByStatus")
	public List<Visitor> getAllVisitorsByStatus(@RequestBody Visitor visitor) {
		return service.getAllVisitorsByStatus(visitor);

	}
	
	@PostMapping("/unitvisitorsByStatus")
	public List<Visitor> getAllUnitVisitorsByStatus(@RequestBody VisitorDetailsVO visitor) {
		return service.getAllUnitVisitorsByStatus(visitor);

	}
	
	@PostMapping("/search")
	public List<Visitor> visitorSearch(@RequestBody VisitorRequest visitorRequest) {
		return service.visitorSearch(visitorRequest);

	}
	
	@GetMapping("/searchbyMobileNo")
	public List<Visitor> visitorSearchbymob(String MobileNumber) {
		return service.visitorSearchbymob(MobileNumber);

	}
	
	@PostMapping("/searchbyUnitID")
	public List<Visitor> unitvisitorSearch(@RequestBody VisitorRequest visitorRequest) {
		return service.unitvisitorSearch(visitorRequest);

	}
	
	@PutMapping("/updateStatus")
	public Visitor updateVisitorStatus(@RequestParam Long visitorId, @RequestParam String status,@RequestParam Long VisitingScheduleID) {
		return service.updateVisitorStatus(visitorId,status, VisitingScheduleID);
	}
	
	@GetMapping("/VisitorupdateStatus")
	public ServiceResponse VisitorupdateVisitorStatus(@RequestParam Long visitorId, @RequestParam String status,@RequestParam Long VisitingScheduleID) {
		 service.updateVisitorStatus(visitorId,status, VisitingScheduleID);
		 return new ServiceResponse("success", "Status updation successfully","");
	}
	
	@GetMapping("/otp/{otp}")
	public VisitorRequest getVisitorByOTP(@PathVariable(name = "otp")Integer otp) {
		return  service.getVisitorByOTP(otp);
	}
	
	
	@GetMapping("/{visitorid}")
	public Visitor getVisitor(@PathVariable(name = "visitorid")Long visitorid) {
		return  service.getVisitor(visitorid);
	}
	
	 /*@DeleteMapping("/{visitorid}")
	    public void deleteVisitor(@PathVariable(name="visitorid")Long visitorid) {
	    	service.delete(visitorid);
	    }*/
	
	
	 @PutMapping(value = "/{visitorid}")
	    public Visitor updateVisitor(@PathVariable(value = "visitorid")Long  visitorid,@RequestBody Visitor visitor ){
	        return service.updateVisitor(visitor, visitorid);
	        		
	 }
	 
	 
	 @GetMapping("/search")
		public List<Visitor> findVisitor(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("createdate") Date createdate,
				@RequestParam("visitorfullname") String visitorfullname) {
		 
		 	System.out.println(createdate +" , "+visitorfullname);
			return service.findByDateName(createdate, visitorfullname);		
		} 
	  
	  
	 @GetMapping("/greylist")
	 public List<Visitor> getVisitorGreyList() {
			return service.getBlockedVisitorList();

	 }
	 
	 
	 @GetMapping("/GetVisitorDetailsApi")
		public List<VisitorDetailsApi> getvisitorDetailsApi() {
		
		return service.getvisitorDetailsApi();
     
		}
	 @GetMapping("/GetApprovalVisitorDetailsApi")
		public List<VisitorDetailsApi> getApprovalvisitorDetailsApi(@RequestParam int UnitId ) {
		
		return service.getApprovalvisitorDetailsApi(UnitId);
  
		}
	 
	 @GetMapping("/GetVisitorDetailsByOtp/{otp}")
	 public Object getVisitorDetailsApiByOtp(@PathVariable(name = "otp")Integer otp) {
		 return service.getVisitorDetailsApiByOtp(otp);
	 }
	 
	 
	 @GetMapping("/visitorStatusUpdation")
	 public ServiceResponse visitorStatusUpdation(@RequestParam Long visitorId,@RequestParam String status) {
		 service.visitorStatusUpdation(visitorId, status);
			return new ServiceResponse("success", "Status updation successfully","");
	 }
	 
	 @GetMapping("/visitorCancel")
	 public ServiceResponse visitorCancel(@RequestParam Long visitorId,@RequestParam String Mobile,@RequestParam String Otp) {
		 service.visitorCancel(visitorId, Mobile,Otp);
			return new ServiceResponse("success", "Status updation successfully","");
	 }
	 
	 
	 
	 @PostMapping("/uploadImage")
		public ServiceResponse visitorStatusUpdationByImage(@RequestParam Long visitorId,@RequestParam String status,@RequestParam("file") MultipartFile file,@RequestParam Long VisitingScheduleID) {	 
		 String fileName = StringUtils.cleanPath(file.getOriginalFilename());
			//Path path = Paths.get(fileName + fileName);
			try {
				   byte[] bytes = file.getBytes();
		            Path path = Paths.get(context.getRealPath("files/download/") + fileName);
		            Files.write(path, bytes);

			} catch (IOException e) {
				e.printStackTrace();
			}
			String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/download/")
					.path(fileName)
					.toUriString();
	 	 		 
	 	 service.visitorImageUpload(visitorId, status, fileDownloadUri,VisitingScheduleID);
			return new ServiceResponse("success", "Status updation successfully","");
		}

//	 String visaUrl, String passportUrl, String cFormUrl
	 
	 @PostMapping("/uploadDocument")
		public ServiceResponse visitorStatusUpdationByDocument(@RequestParam Long visitorId,@RequestParam("visaUrl") MultipartFile visaUrl,
				@RequestParam("passportUrl") MultipartFile passportUrl,@RequestParam("cFormUrl") MultipartFile cFormUrl) {
		 
		 String fileName = StringUtils.cleanPath(visaUrl.getOriginalFilename());
		 String fileNames = StringUtils.cleanPath(passportUrl.getOriginalFilename());
		 String fileNamess = StringUtils.cleanPath(cFormUrl.getOriginalFilename());
			
		 
		 
			//Path path = Paths.get(fileName + fileName);
			try {
				   byte[] bytes = fileName.getBytes();
				   byte[] bytes1 = fileNames.getBytes();
				   byte[] bytes2 = fileNamess.getBytes();
		            Path path = Paths.get(context.getRealPath("files/documents/") + fileName);
		            Path path1 = Paths.get(context.getRealPath("files/documents/") + fileNames);
		            Path path2 = Paths.get(context.getRealPath("files/documents/") + fileNamess);
			              
		            
		            
		            
		            Files.write(path, bytes);
		            Files.write(path1, bytes1);
		            Files.write(path2, bytes2);


		            
			} catch (IOException e) {
				e.printStackTrace();
			}
			String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/documents/")
					.path(fileName)
					.toUriString();
		 		 
			
			String fileDownloadUrii = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/documents/")
					.path(fileNames)
					.toUriString();
		 	
			String fileDownloadUriii = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/documents/")
					.path(fileNamess)
					.toUriString();
		 	
			
		 service.foreignVisitorDocumentsUpload(visitorId, fileDownloadUri, fileDownloadUrii, fileDownloadUriii);
			return new ServiceResponse("success", "Status updation successfully","");
		}

	 
	 @GetMapping("/visitorApproval")
	 public ServiceResponse visitorApprovalStatus(@RequestParam Long visitorId,@RequestParam String approveStatus,@RequestParam String rejectedRemarks,@RequestParam Long VisitingScheduleID) {
		 service.visitorApprove(visitorId, approveStatus, rejectedRemarks, VisitingScheduleID);
			return new ServiceResponse("success", "Status updation successfully","");
	 }
	 

//	 @GetMapping("/visitorReject")
//	 public ServiceResponse visitorRejectedStatus(@RequestParam Long visitorId,@RequestParam String rejectedRemarks,@RequestParam String approveStatus) {
//		 service.visitorReject(visitorId, rejectedRemarks, approveStatus);
//			return new ServiceResponse("success", "Status updation successfully");
//	 }

	 
	 
	 @GetMapping("/approvalStatus")
		public List<Visitor> getAllVisitorsByApprovalStatus(@RequestParam String approveStatus) {
		 return service.getListByApproveStatus(approveStatus);
	 }
	 
	 
	 @GetMapping("/GetVisitorDetailsByUnitId")
	 public List<Visitor> getVisitorDetailsByUnitId(@RequestParam int unitId) {
		 return service.getVisitorByUnitIdAndApproveStatus(unitId);
	 }
	
	 
	 @GetMapping("/mainGateCheckOut")
	 public ServiceResponse visitorMainGateCheckOut(@RequestParam Long visitorId,@RequestParam Long visitingScheduleId) {
		 service.visitorStatusUpdate(visitorId, visitingScheduleId);
			return new ServiceResponse("success", "Status updation successfully","");
	 }
	 
	 
	 
//	 @GetMapping("/visitorUnitCheckInStatusUpdation")
//	 public ServiceResponse visitorUnitCheckInStatusUpdation(@RequestParam Long visitorId,@RequestParam String unitCheckIn,@RequestParam Long visitingscheduleid) {
//		 service.visitorUnitCheckInUpdation(visitorId, unitCheckIn, visitingscheduleid);
//			return new ServiceResponse("success", "Status updation successfully");
//	 }
	 
	
//	 
//	 @GetMapping("/visitorUnitCheckOutStatusUpdation")
//	 public ServiceResponse visitorUnitCheckOutStatusUpdation(@RequestParam Long visitorId,@RequestParam String unitCheckOut) {
//		 service.visitorUnitCheckOutUpdation(visitorId, unitCheckOut);
//			return new ServiceResponse("success", "Status updation successfully");
//	 }
//	
//	 
//	 @GetMapping("/visitorunitStatusUpdation")
//	 public ServiceResponse visitorunitStatusUpdation(@RequestParam Long visitorId,@RequestParam String unitStatus) {
//		 service.visitorunitStatusUpdation(visitorId, unitStatus);
//			return new ServiceResponse("success", "Status updation successfully");
//	 }
//	 
//
//	 @GetMapping("/visitorMainGateStatusUpdation")
//	 public ServiceResponse visitormainGateStatusUpdation(@RequestParam Long visitorId,@RequestParam String mainGateStatus) {
//		 service.visitorMainGateStatusUpdation(visitorId, mainGateStatus);
//			return new ServiceResponse("success", "Status updation successfully");
//	 }
//
	 
	 
	 
//	 @PostMapping("/uploadDocument")
//	  public ServiceResponse uploadFiles(@RequestParam Long visitorId,@RequestParam("files") MultipartFile[] files) {
//	    String message = "";
//	    try {
//	      List<String> fileNames = new ArrayList<>();
//
//	      Arrays.asList(files).stream().forEach(file -> {
//	    	  service.foreignVisitorDocumentsUpload(visitorId, file);
//	        fileNames.add(file.getOriginalFilename());
//	      });
//
//	      message = "Uploaded the files successfully: " + fileNames;
//	    //  return ResponseEntity.status(HttpStatus.OK).body(new ResponseMessage(message));
//	    } catch (Exception e) {
//	      message = "Fail to upload files!";
//	     
//	    }
//	    return new ServiceResponse("success", "Status updation successfully");
//	  }
//	 
	 
	 
	 
		 
	 @GetMapping("/getGreyList")
	 public List<VisitorDetailsApi> getGreyList(){
		 return service.getGreyList();
	 }
	 
	 
//	 @GetMapping(value ="id/{visitorId}")
//	 public List<AdditionalVisitor> getAdditionalVisitor(@PathVariable(name="visitorId")Long visitorId) {
//		return service.getAllAdditionalVisitor(visitorId);
//	 }

	 
//     @PostMapping("")
//	 public VisitingDetails save(@RequestBody VisitingDetails visitingdetails) {
//		 return dservice.saveVisitingDetails(visitingdetails);
//	 }
	
	 
	 
//	 @GetMapping("/date")
//	 public List<VisitingSchedule> findDate(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("startdate") Date startdate,
//			 @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @RequestParam("enddate") Date enddate){
//		 
//		 System.out.println(startdate +" , "+enddate);
//		 return service.findByDate(startdate, enddate);
//	 }
	 
	 
	 
//	 @GetMapping("/visitorEnum")
//	  public String handleRequest(@RequestParam("name") VisitorEnum visitorEnum) {
//	      return "response for " + visitorEnum;
//	  }
//	 
//	 public int getVisitorEnum() {
//	        return visitorEnum.ordinal();
//	    }
	
	 @PostMapping("/uploadInterviewDoc")
		public ServiceResponse uploadInterViewDocument(@RequestParam("visitorId")Long visitorId,@RequestParam(value ="documentUploadUrl",required=false) MultipartFile documentUploadUrl) {
		 String fileName = StringUtils.cleanPath(documentUploadUrl.getOriginalFilename());
			//Path path = Paths.get(fileName + fileName);
			try {
				   byte[] bytes = documentUploadUrl.getBytes();
		            Path path = Paths.get(context.getRealPath("files/documents/") + fileName);
		            Files.write(path, bytes);

			} catch (IOException e) {
				e.printStackTrace();
			}
			String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
					.path("/files/documents/")
					.path(fileName)
					.toUriString();
	 	 		 
			service.uploadInterViewDoc(visitorId, fileDownloadUri);
			return new ServiceResponse("success", "Status updation successfully","");

	 }
	 
	 @GetMapping("/GetVisitorsbyUnit")
		public List<MVisitors> GetVisitorsbyUnit(@RequestParam("UnitId")int UnitId,@RequestParam("Status")String Status
				,@RequestParam("FromDate")String FromDate,@RequestParam("Todate")String Todate) {
		
		return service.GetVisitorsbyUnit(UnitId,Status,FromDate,Todate);

		}

	 @GetMapping("/GetVisitorTransactions")
	 public List<MVisitorTransaction> GetVisitorTransactions(@RequestParam("VisitorId")int VisitorId,@RequestParam("TrType")int TrType){
		 return service.GetVisitorTransactions(VisitorId,TrType);
	 }
	
	
}
