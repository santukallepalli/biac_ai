package com.biac.vms.entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.biac.vms.model.MVisitorTransaction;
import com.biac.vms.model.MVisitors;
import com.biac.vms.model.VisitorDetailsApi;
import com.biac.vms.visitorenum.VisitorEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@SqlResultSetMappings({
   
	 @SqlResultSetMapping(
	            name = "VisitorDetailsmapping",
	            classes = @ConstructorResult(
	                    targetClass = VisitorDetailsApi.class,
	                    columns = {
	                        @ColumnResult(name = "status",type = String.class),
	                        @ColumnResult(name = "visitorFullName",type = String.class),
	                        @ColumnResult(name = "phoneNo",type = String.class),
	                        @ColumnResult(name = "whomToMeet",type = Integer.class),
	                        @ColumnResult(name = "visitingCompanyId",type = Integer.class),
	                        @ColumnResult(name = "visitorId",type = Long.class),
	                        @ColumnResult(name = "UnitName",type = String.class),
	                        @ColumnResult(name = "EmpName",type = String.class),
	                        @ColumnResult(name = "vehicleNo",type = String.class),
	                        @ColumnResult(name = "visitingPurpose",type = String.class),
	                        @ColumnResult(name = "startTimeOfDay",type = String.class),
	                        @ColumnResult(name = "endTimeOfDay",type = String.class),
	                        @ColumnResult(name = "profilePicture",type = String.class),
	                        @ColumnResult(name = "startDate",type = Date.class),
	                        @ColumnResult(name = "email",type = String.class),
	                        @ColumnResult(name = "visitorAddress",type = String.class),
	                        @ColumnResult(name = "visitingScheduleId",type = Integer.class),
	                        @ColumnResult(name = "approveStatus",type = String.class),
	                        @ColumnResult(name = "visitorCompanyName",type = String.class),
	                        @ColumnResult(name = "idProofNumber",type = String.class),
	                        @ColumnResult(name = "PassCode",type = String.class),
	                        @ColumnResult(name = "CheckIN",type = String.class),
	                        @ColumnResult(name = "CheckOUT",type = String.class),
	                        @ColumnResult(name = "nightPermission",type = String.class),
	                        @ColumnResult(name = "Multientry",type = String.class),
	                        @ColumnResult(name = "ContainerNumber",type = String.class)
	                    
	                    })),
	 
	
    



@SqlResultSetMapping(
        name = "VisitorsListmapping",
        classes = @ConstructorResult(
                targetClass = MVisitors.class,
                columns = {
                    @ColumnResult(name = "status",type = String.class),
                    @ColumnResult(name = "visitorFullName",type = String.class),
                    @ColumnResult(name = "phoneNo",type = String.class),
                    @ColumnResult(name = "whomToMeet",type = Integer.class),
                    @ColumnResult(name = "visitingCompanyId",type = Integer.class),
                    @ColumnResult(name = "visitorId",type = Long.class),
                    @ColumnResult(name = "UnitName",type = String.class),
                    @ColumnResult(name = "EmpName",type = String.class),
                    @ColumnResult(name = "vehicleNo",type = String.class),
                    @ColumnResult(name = "visitingPurpose",type = String.class),
                    @ColumnResult(name = "startTimeOfDay",type = String.class),
                    @ColumnResult(name = "endTimeOfDay",type = String.class),
                    @ColumnResult(name = "profilePicture",type = String.class),
                    @ColumnResult(name = "startDate",type = Date.class),
                    @ColumnResult(name = "email",type = String.class),
                    @ColumnResult(name = "visitorAddress",type = String.class),
                    @ColumnResult(name = "visitingScheduleId",type = Integer.class),
                    @ColumnResult(name = "approveStatus",type = String.class),
                    @ColumnResult(name = "visitorCompanyName",type = String.class),
                    @ColumnResult(name = "idProofNumber",type = String.class),
                    @ColumnResult(name = "PassCode",type = String.class),
                    @ColumnResult(name = "CheckIN",type = String.class),
                    @ColumnResult(name = "CheckOUT",type = String.class),
                    @ColumnResult(name = "nightPermission",type = String.class),
                    @ColumnResult(name = "Multientry",type = String.class),
                    @ColumnResult(name = "VisitorType",type = String.class)
                
                })),


@SqlResultSetMapping(
        name = "VisitortransactionMapping",
        classes = @ConstructorResult(
                targetClass = MVisitorTransaction.class,
                columns = {
                    @ColumnResult(name = "Name",type = String.class),
                    @ColumnResult(name = "Date",type = String.class),
                    @ColumnResult(name = "Status",type = String.class),
                    @ColumnResult(name = "InOutTime",type = String.class),
                  
                  
                
                }))
	 
})

@ConfigurationProperties(prefix = "file")
@Table(name = "VISITOR_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "visitorId")
public class Visitor implements Serializable{

	private static final long serialVersionUID = -4899320832787335877L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VISITOR_ID")
	private Long visitorId;

	@Column(name = "VISITOR_FULL_NAME")
	private String visitorFullName;
	
	@Column(name = "GENDER")
	private String gender;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "DOB")
	private Date dob;
	
	@Column(name = "EMAIL")
	private String email;
	
	@Column(name = "PHONE")
	private String phoneNo;
	
	@Column(name = "ALTERNATE_PHONE")
	private String alternatePhoneNo;
	
	@Column(name = "COMING_FROM")
	private String comingFrom;
	
	@Column(name = "VISITOR_ADDRESS")
	private String visitorAddress;
	
	@Column(name = "CREATE_BY")
	private String createdBy;
	
	@Column(name = "CREATE_DATE")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date createdDate;
	
	@Column(name = "UPDATE_BY")
	private String updatedBy;
	
	@Column(name = "UPDATE_DATE")
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	private Date updatedDate;
	
	@Column(name = "IDENTITY_TYPE")
	private String identityType;
	
	@Column(name = "IDENTITY_NO")
	private String identityNo;
	
	
	@Column(name = "STATUS")
	private String status;
	
	@Column(name="UPLOAD")
	private String upload;
		
	@Column(name="NATIONALITY")
	private String nationality;
	
	@Column(name="PASSPORT_NUMBER")
	private String passportNumber;
	
	@Column(name="VISA_TYPE")
	private String visaType;
	
	@Column(name="VISA_NUMBER")
	private String visaNumber;
	
	@Column(name="AADHAR_NUMBER")
	private Long aadharNumber;
	
	@Column(name="IS_VIP")
	private Boolean isVIP;
	
	@Column(name="PROFILE_PICTURE")
	private String profilePicture;

//	@Column(name="DOCUMENT")
//	private String document;
	
	@Column(name="VISA_FILE")
	private String visaFile;
	
	@Column(name="PASSPORT_FILE")
	private String passportFile;
	
	@Column(name="CFORM")
	private String cForm;
	
	@Enumerated(EnumType.ORDINAL)
	private VisitorEnum visitorEnum;
	
	@Column(name="NIGHT_PERMISSION")
	private String nightPermission;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="VISA_EXPIRY_DATE")
	private Date visaExpiryDate;
	
	@Column(name="SINGLE_ENTRY")
	private Boolean singleEntry;
	
	@Column(name="MULTIPLE_ENTRY")
	private Boolean multipleEntry;
	
	@Column(name="IDPROOF_TYPE")
	private String idProofType;
	
	@Column(name="IDPROOF_NUMBER")
	private String idProofNumber;
	
	@Column(name="APPROVE_STATUS")
	private String approveStatus;
	
	@Column(name="REJECTED_REMARKS")
	private String rejectedRemarks;
	
	@Column(name="InterView_Doc")
	private String interviewDoc;
	
	@Column(name = "CLEANER_NAME")
	private String cleanerName;
	
	@Column(name = "CONTAINER_NO")
	private String containerNo;
	
//	@Column(name="UNIT_CHECKIN")
//	private String unitCheckIn;
//	
//	@Column(name="UNIT_CHECKOUT")
//	private String unitCheckOut;
//	
//	@Column(name="UNIT_STATUS")
//	private String unitStatus;
//	
//	@Column(name="MAINGATE_STATUS")
//	private String mainGateStatus;

	@OneToMany(mappedBy = "visitor", cascade = CascadeType.ALL, fetch=FetchType.LAZY)
	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
	private Set<VisitingDetails> visitingDetails = new HashSet<>();
	
	@OneToMany(mappedBy = "visitor", cascade = CascadeType.ALL, fetch=FetchType.LAZY)
	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
//	@JoinColumn(name="VISITOR_ID",referencedColumnName="VISITOR_ID")
	private List<AdditionalVisitor> additionalVisitor = new ArrayList<>();
	
	
	
	public Boolean getSingleEntry() {
		return singleEntry;
	}

	public void setSingleEntry(Boolean singleEntry) {
		this.singleEntry = singleEntry;
	}

	public Boolean getMultipleEntry() {
		return multipleEntry;
	}

	public void setMultipleEntry(Boolean multipleEntry) {
		this.multipleEntry = multipleEntry;
	}

	public List<AdditionalVisitor> getAdditionalVisitor() {
		return additionalVisitor;
	}

	public void setAdditionalVisitor(List<AdditionalVisitor> additionalVisitor) {
		this.additionalVisitor = additionalVisitor;
	}

	public Long getVisitorId() {
		return visitorId;
	}

	public void setVisitorId(Long visitorId) {
		this.visitorId = visitorId;
	}

	public String getVisitorFullName() {
		return visitorFullName;
	}

	public void setVisitorFullName(String visitorFullName) {
		this.visitorFullName = visitorFullName;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public Date getDob() {
		return dob;
	}

	public void setDob(Date dob) {
		this.dob = dob;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNo() {
		return phoneNo;
	}

	public void setPhoneNo(String phoneNo) {
		this.phoneNo = phoneNo;
	}

	public String getAlternatePhoneNo() {
		return alternatePhoneNo;
	}

	public void setAlternatePhoneNo(String alternatePhoneNo) {
		this.alternatePhoneNo = alternatePhoneNo;
	}

	public String getComingFrom() {
		return comingFrom;
	}

	public void setComingFrom(String comingFrom) {
		this.comingFrom = comingFrom;
	}

	public String getVisitorAddress() {
		return visitorAddress;
	}

	public void setVisitorAddress(String visitorAddress) {
		this.visitorAddress = visitorAddress;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public Date getCreatedDate() {
		return createdDate;
	}

	public void setCreatedDate(Date createdDate) {
		this.createdDate = createdDate;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(String updatedBy) {
		this.updatedBy = updatedBy;
	}

	public Date getUpdatedDate() {
		return updatedDate;
	}

	public void setUpdatedDate(Date updatedDate) {
		this.updatedDate = updatedDate;
	}

	public String getIdentityType() {
		return identityType;
	}

	public void setIdentityType(String identityType) {
		this.identityType = identityType;
	}

	public String getIdentityNo() {
		return identityNo;
	}

	public void setIdentityNo(String identityNo) {
		this.identityNo = identityNo;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Set<VisitingDetails> getVisitingDetails() {
		return visitingDetails;
	}

	public void setVisitingDetails(Set<VisitingDetails> visitingDetails) {
		this.visitingDetails = visitingDetails;
	}
	

	
		
	public String getUpload() {
		return upload;
	}

	
	public void setUpload(String upload) {
		this.upload = upload;
	}

	public String getNationality() {
		return nationality;
	}

	public void setNationality(String nationality) {
		this.nationality = nationality;
	}

	public String getPassportNumber() {
		return passportNumber;
	}

	public void setPassportNumber(String passportNumber) {
		this.passportNumber = passportNumber;
	}

	public String getVisaType() {
		return visaType;
	}

	public void setVisaType(String visaType) {
		this.visaType = visaType;
	}

	public String getVisaNumber() {
		return visaNumber;
	}

	public void setVisaNumber(String visaNumber) {
		this.visaNumber = visaNumber;
	}

	public Long getAadharNumber() {
		return aadharNumber;
	}

	public void setAadharNumber(Long aadharNumber) {
		this.aadharNumber = aadharNumber;
	}

	public Boolean getIsVIP() {
		return isVIP;
	}

	public void setIsVIP(Boolean isVIP) {
		this.isVIP = isVIP;
	}

	public String getProfilePicture() {
		return profilePicture;
	}

	public void setProfilePicture(String profilePicture) {
		this.profilePicture = profilePicture;
	}
	
	

	public VisitorEnum getVisitorEnum() {
		return visitorEnum;
	}

	public void setVisitorEnum(VisitorEnum visitorEnum) {
		this.visitorEnum = visitorEnum;
	}
	
	
	

	public String getNightPermission() {
		return nightPermission;
	}

	public void setNightPermission(String nightPermission) {
		this.nightPermission = nightPermission;
	}

	public Date getVisaExpiryDate() {
		return visaExpiryDate;
	}

	public void setVisaExpiryDate(Date visaExpiryDate) {
		this.visaExpiryDate = visaExpiryDate;
	}

	
	
	
	
	
	
//	public String getDocument() {
//		return document;
//	}
//
//	public void setDocument(String document) {
//		this.document = document;
//	}
	
	
	

	public String getVisaFile() {
		return visaFile;
	}

	public void setVisaFile(String visaFile) {
		this.visaFile = visaFile;
	}

	public String getPassportFile() {
		return passportFile;
	}

	public void setPassportFile(String passportFile) {
		this.passportFile = passportFile;
	}

	public String getcForm() {
		return cForm;
	}

	public void setcForm(String cForm) {
		this.cForm = cForm;
	}
	
	
	public String getIdProofType() {
		return idProofType;
	}

	public void setIdProofType(String idProofType) {
		this.idProofType = idProofType;
	}

	public String getIdProofNumber() {
		return idProofNumber;
	}

	public void setIdProofNumber(String idProofNumber) {
		this.idProofNumber = idProofNumber;
	}
	
	

	public String getApproveStatus() {
		return approveStatus;
	}

	public void setApproveStatus(String approveStatus) {
		this.approveStatus = approveStatus;
	}

	public String getRejectedRemarks() {
		return rejectedRemarks;
	}

	public void setRejectedRemarks(String rejectedRemarks) {
		this.rejectedRemarks = rejectedRemarks;
	}
	
	public String getInterViewDoc() {
		return interviewDoc;
	}

	public void setInterViewDoc(String interviewDoc) {
		this.interviewDoc = interviewDoc;
	}
	
	public String getCleanerName() {
		return cleanerName;
	}

	public void setCleanerName(String cleanerName) {
		this.cleanerName = cleanerName;
	}

	public String getContainerNo() {
		return containerNo;
	}

	public void setContainerNo(String containerNo) {
		this.containerNo = containerNo;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((aadharNumber == null) ? 0 : aadharNumber.hashCode());
		result = prime * result + ((alternatePhoneNo == null) ? 0 : alternatePhoneNo.hashCode());
		result = prime * result + ((comingFrom == null) ? 0 : comingFrom.hashCode());
		result = prime * result + ((createdBy == null) ? 0 : createdBy.hashCode());
		result = prime * result + ((createdDate == null) ? 0 : createdDate.hashCode());
		result = prime * result + ((dob == null) ? 0 : dob.hashCode());
		result = prime * result + ((email == null) ? 0 : email.hashCode());
		
		result = prime * result + ((gender == null) ? 0 : gender.hashCode());
		result = prime * result + ((identityNo == null) ? 0 : identityNo.hashCode());
		result = prime * result + ((identityType == null) ? 0 : identityType.hashCode());
		result = prime * result + ((isVIP == null) ? 0 : isVIP.hashCode());
		result = prime * result + ((nationality == null) ? 0 : nationality.hashCode());
		result = prime * result + ((passportNumber == null) ? 0 : passportNumber.hashCode());
		result = prime * result + ((phoneNo == null) ? 0 : phoneNo.hashCode());
		result = prime * result + ((profilePicture == null) ? 0 : profilePicture.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		
		result = prime * result + ((updatedBy == null) ? 0 : updatedBy.hashCode());
		result = prime * result + ((updatedDate == null) ? 0 : updatedDate.hashCode());
		result = prime * result + ((upload == null) ? 0 : upload.hashCode());
		result = prime * result + ((visaNumber == null) ? 0 : visaNumber.hashCode());
		result = prime * result + ((visaType == null) ? 0 : visaType.hashCode());
//		result = prime * result + ((visitingDetails == null) ? 0 : visitingDetails.hashCode());
		result = prime * result + ((visitorAddress == null) ? 0 : visitorAddress.hashCode());
		result = prime * result + ((visitorEnum == null) ? 0 : visitorEnum.hashCode());
		result = prime * result + ((visitorFullName == null) ? 0 : visitorFullName.hashCode());
		result = prime * result + ((visitorId == null) ? 0 : visitorId.hashCode());
		result = prime * result + ((nightPermission == null) ? 0 : nightPermission.hashCode());
		result = prime * result + ((visaExpiryDate == null) ? 0 : visaExpiryDate.hashCode());
//		result = prime * result + ((document == null) ? 0 : document.hashCode());
		result = prime * result + ((visaFile == null) ? 0 : visaFile.hashCode());
		result = prime * result + ((passportFile == null) ? 0 : passportFile.hashCode());
		result = prime * result + ((cForm == null) ? 0 : cForm.hashCode());
		result = prime * result + ((singleEntry == null) ? 0 : singleEntry.hashCode());
		result = prime * result + ((multipleEntry == null) ? 0 : multipleEntry.hashCode());
		
		result = prime * result + ((idProofType == null) ? 0 : idProofType.hashCode());
		result = prime * result + ((idProofNumber == null) ? 0 : idProofNumber.hashCode());
		
		result = prime * result + ((approveStatus == null) ? 0 : approveStatus.hashCode());
		result = prime * result + ((rejectedRemarks == null) ? 0 : rejectedRemarks.hashCode());
		
		result = prime * result + ((interviewDoc == null) ? 0 : interviewDoc.hashCode());
		
		result = prime * result + ((cleanerName == null) ? 0 : cleanerName.hashCode());
		result = prime * result + ((containerNo == null) ? 0 : containerNo.hashCode());
		
		
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Visitor other = (Visitor) obj;
		if (aadharNumber == null) {
			if (other.aadharNumber != null)
				return false;
		} else if (!aadharNumber.equals(other.aadharNumber))
			return false;
		if (alternatePhoneNo == null) {
			if (other.alternatePhoneNo != null)
				return false;
		} else if (!alternatePhoneNo.equals(other.alternatePhoneNo))
			return false;
		if (comingFrom == null) {
			if (other.comingFrom != null)
				return false;
		} else if (!comingFrom.equals(other.comingFrom))
			return false;
		if (createdBy == null) {
			if (other.createdBy != null)
				return false;
		} else if (!createdBy.equals(other.createdBy))
			return false;
		if (createdDate == null) {
			if (other.createdDate != null)
				return false;
		} else if (!createdDate.equals(other.createdDate))
			return false;
		if (dob == null) {
			if (other.dob != null)
				return false;
		} else if (!dob.equals(other.dob))
			return false;
		if (email == null) {
			if (other.email != null)
				return false;
		} else if (!email.equals(other.email))
			return false;
		
		if (gender == null) {
			if (other.gender != null)
				return false;
		} else if (!gender.equals(other.gender))
			return false;
		if (identityNo == null) {
			if (other.identityNo != null)
				return false;
		} else if (!identityNo.equals(other.identityNo))
			return false;
		if (identityType == null) {
			if (other.identityType != null)
				return false;
		} else if (!identityType.equals(other.identityType))
			return false;
		if (isVIP == null) {
			if (other.isVIP != null)
				return false;
		} else if (!isVIP.equals(other.isVIP))
			return false;
		if (nationality == null) {
			if (other.nationality != null)
				return false;
		} else if (!nationality.equals(other.nationality))
			return false;
		if (passportNumber == null) {
			if (other.passportNumber != null)
				return false;
		} else if (!passportNumber.equals(other.passportNumber))
			return false;
		if (phoneNo == null) {
			if (other.phoneNo != null)
				return false;
		} else if (!phoneNo.equals(other.phoneNo))
			return false;
		if (profilePicture == null) {
			if (other.profilePicture != null)
				return false;
		} else if (!profilePicture.equals(other.profilePicture))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
	
		if (updatedBy == null) {
			if (other.updatedBy != null)
				return false;
		} else if (!updatedBy.equals(other.updatedBy))
			return false;
		if (updatedDate == null) {
			if (other.updatedDate != null)
				return false;
		} else if (!updatedDate.equals(other.updatedDate))
			return false;
		if (upload == null) {
			if (other.upload != null)
				return false;
		} else if (!upload.equals(other.upload))
			return false;
		if (visaNumber == null) {
			if (other.visaNumber != null)
				return false;
		} else if (!visaNumber.equals(other.visaNumber))
			return false;
		if (visaType == null) {
			if (other.visaType != null)
				return false;
		} else if (!visaType.equals(other.visaType))
			return false;
//		if (visitingDetails == null) {
//			if (other.visitingDetails != null)
//				return false;
//		} else if (!visitingDetails.equals(other.visitingDetails))
//			return false;
		if (visitorAddress == null) {
			if (other.visitorAddress != null)
				return false;
		} else if (!visitorAddress.equals(other.visitorAddress))
			return false;
		if (visitorEnum != other.visitorEnum)
			return false;
		if (visitorFullName == null) {
			if (other.visitorFullName != null)
				return false;
		} else if (!visitorFullName.equals(other.visitorFullName))
			return false;
		if (visitorId == null) {
			if (other.visitorId != null)
				return false;
		} else if (!visitorId.equals(other.visitorId))
			return false;
		
		
		if (nightPermission == null) {
			if (other.nightPermission != null)
				return false;
		} else if (!nightPermission.equals(other.nightPermission))
			return false;
		
		if (visaExpiryDate == null) {
			if (other.visaExpiryDate != null)
				return false;
		} else if (!visaExpiryDate.equals(other.visaExpiryDate))
			return false;
		

		if (visaFile == null) {
			if (other.visaFile != null)
				return false;
		} else if (!visaFile.equals(other.visaFile))
			return false;
	
		
		if (passportFile == null) {
			if (other.passportFile != null)
				return false;
		} else if (!passportFile.equals(other.passportFile))
			return false;
		
		
		if (cForm == null) {
			if (other.cForm != null)
				return false;
		} else if (!cForm.equals(other.cForm))
			return false;
		
		
		
		
		if (singleEntry == null) {
			if (other.singleEntry != null)
				return false;
		} else if (!singleEntry.equals(other.singleEntry))
			return false;
		
		
		if (multipleEntry == null) {
			if (other.multipleEntry != null)
				return false;
		} else if (!multipleEntry.equals(other.multipleEntry))
			return false;
		
		
		if (idProofType == null) {
			if (other.idProofType != null)
				return false;
		} else if (!idProofType.equals(other.idProofType))
			return false;
	
		
		if (idProofNumber == null) {
			if (other.idProofNumber != null)
				return false;
		} else if (!idProofNumber.equals(other.idProofNumber))
			return false;
		
		if (approveStatus == null) {
			if (other.approveStatus != null)
				return false;
		} else if (!approveStatus.equals(other.approveStatus))
			return false;
	
		
		if (rejectedRemarks == null) {
			if (other.rejectedRemarks != null)
				return false;
		} else if (!rejectedRemarks.equals(other.rejectedRemarks))
			return false;
	
	
		
		
	if (interviewDoc == null) {
		if (other.interviewDoc != null)
			return false;
	 } else if (!interviewDoc.equals(other.interviewDoc))
			return false;
		
	if (cleanerName == null) {
		if (other.cleanerName != null)
			return false;
	 } else if (!cleanerName.equals(other.cleanerName))
			return false;
	
		
	if (containerNo == null) {
		if (other.containerNo != null)
			return false;
	 } else if (!containerNo.equals(other.containerNo))
			return false;
		
		
		return true;
	}

	@Override
	public String toString() {
		return "Visitor [visitorId=" + visitorId + ", visitorFullName=" + visitorFullName + ","
				+ "nightPermission=" + nightPermission + ",visaExpiryDate=" + visaExpiryDate + ","
						+ "singleEntry=" + singleEntry + ",multipleEntry=" + multipleEntry + ", gender=" + gender
				+ ", dob=" + dob + ", email=" + email + ", phoneNo=" + phoneNo + ", alternatePhoneNo="
				+ alternatePhoneNo + ", comingFrom=" + comingFrom + ", visitorAddress=" + visitorAddress
				+ ", createdBy=" + createdBy + ", createdDate=" + createdDate + ", updatedBy=" + updatedBy
				+ ", updatedDate=" + updatedDate + ", identityType=" + identityType + ", identityNo=" + identityNo
				+ ", status=" + status + ", upload=" + upload + ", nationality=" + nationality + ", passportNumber="
				+ passportNumber + ", visaType=" + visaType + ", visaNumber=" + visaNumber + ", aadharNumber="
				+ aadharNumber + ", isVIP=" + isVIP + ",visaFile=" + visaFile + ",passportFile=" + passportFile + ","
						+ " profilePicture=" + profilePicture + ","
						+ " cForm=" + cForm + ", visitorEnum="+ visitorEnum + ",idProofNumber="+ idProofNumber +","
								+ "idProofType="+ idProofType +",approveStatus="+ approveStatus +","
										+ "rejectedRemarks="+ rejectedRemarks +","+ "interviewDoc="+ interviewDoc +","
										+ ""+ "cleanerName="+ cleanerName +","+ "containerNo="+ containerNo +"]";
	}

	

	@Override
	protected Object clone() throws CloneNotSupportedException {
        return super.clone();
    }
	
	
}
