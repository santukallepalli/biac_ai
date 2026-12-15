package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.biac.vehicle.fleet.model.MContractDrivers;
import com.biac.vehicle.fleet.model.MEmployeeRequest;
import com.fasterxml.jackson.annotation.JsonFormat;

@Entity
@SqlResultSetMappings({
	   
	 @SqlResultSetMapping(
	            name = "MEmployeeRequestmapping",
	            classes = @ConstructorResult(
	                    targetClass = MEmployeeRequest.class,
	                    columns = {
	                        @ColumnResult(name = "ID",type = String.class),
	                        @ColumnResult(name = "RouteNo",type = String.class), 
	                        @ColumnResult(name = "VehicleNo",type = String.class)	
	                        }))
})

@Table(name="tblEmployees")
public class VehicleEmployee implements Serializable {

	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "iEmployeeNum")
	private int iEmployeeNum;
	
	@Column(name = "tFirstName")
	private String tFirstName;
	
	@Column(name = "tMiddleName")
	private String tMiddleName;
	
	@Column(name = "tLastName")
	private String tLastName;
	
	@Column(name = "IdDepartment")
	private int IdDepartment;
	
	@Column(name = "tAddress")
	private String tAddress;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "dtEmpDate")
	private Date dtEmpDate;
	
	@Column(name = "tEmail")
	private String tEmail;
	
	@Column(name = "tTel")
	private String tTel;
	
	@Column(name = "tCodePIN")
	private String tCodePIN;
	
	@Column(name = "IdAccessGroup")
	private int IdAccessGroup;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "dtStartDate")
	private Date dtStartDate;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "dtStopDate")
	private Date dtStopDate;
	
	@Column(name = "bValidDate")
	private Boolean bValidDate;
	
	@Column(name = "tFax")
	private String tFax;
	
	@Column(name = "tMobile")
	private String tMobile;
	
	@Column(name = "tPosition")
	private String tPosition;
	
	@Column(name = "tCar")
	private String tCar;
	
	@Column(name = "tNotes")
	private String tNotes;
	
	@Column(name = "bExtended")
	private Boolean bExtended;
	
	@Column(name = "bHandicap")
	private Boolean bHandicap;
	
	@Column(name = "tHomeTel")
	private String tHomeTel;
	
	@Column(name = "vColor")
	private Float vColor;
	
	@Column(name = "bAntpImmun")
	private Boolean bAntpImmun;
	
	@Column(name = "imgPicture")
	private String imgPicture;
	
	@Column(name = "IdTimeGroup")
	private int IdTimeGroup;
	
	@Column(name = "IdOutputsGroup")
	private int IdOutputsGroup;
	
	@Column(name = "bMasterUser")
	private Boolean bMasterUser;
	
	@Column(name = "iCounter")
	private int iCounter;
	
	@Column(name = "bNewCounter")
	private Boolean bNewCounter;
	
	@Column(name = "EmpNumCompany")
	private int EmpNumCompany;
	
	@Column(name = "bEnabledCount")
	private Boolean bEnabledCount;
	
	@Column(name = "bAccessDenied")
	private Boolean bAccessDenied;
	
	@Column(name = "iVisitorUser")
	private int iVisitorUser;
	
	@Column(name = "iVisitorDepartment")
	private int iVisitorDepartment;
	
	@Column(name = "tVisitorUser")
	private String tVisitorUser;
	
	@Column(name = "iVisitorEnableArea")
	private int iVisitorEnableArea;
	
	@Column(name = "bVisitDate")
	private Boolean bVisitDate;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "dtVisitDateTime")
	private Date dtVisitDateTime;
	
	@Column(name = "tVisitorSpecialID")
	private String tVisitorSpecialID;
	
	@Column(name = "tEmailAddress")
	private String tEmailAddress;
	
	@Column(name = "tEmailTo")
	private String tEmailTo;
	
	@Column(name = "tEmailSubject")
	private String tEmailSubject;
	
	@Column(name = "tEmailMsg")
	private String tEmailMsg;
	
	@Column(name = "bColorA")
	private int bColorA;
	
	@Column(name = "bColorR")
	private int bColorR;
	
	@Column(name = "bColorG")
	private int bColorG;
	
	@Column(name = "bColorB")
	private int bColorB;
	
	@Column(name = "tPhotoFile")
	private String tPhotoFile;
	
	@Column(name = "eVisitorDisable")
	private int eVisitorDisable;
	
	@Column(name = "bHLXArm")
	private Boolean bHLXArm;
	
	@Column(name = "tIdentification")
	private String tIdentification;
	
	@Column(name = "tCodePINDuress")
	private String tCodePINDuress;
	
	@Column(name = "wParkingSubGroup")
	private int wParkingSubGroup;
	
	@Column(name = "wCardAndCardGroup")
	private int wCardAndCardGroup;
	
	@Column(name = "iAntipassbackImmunity")
	private int iAntipassbackImmunity;
	
	@Column(name = "bInterlockGroupImmunity")
	private Boolean bInterlockGroupImmunity;
	
	@Column(name = "bEmailNotifications")
	private Boolean bEmailNotifications;
	
	@Column(name = "DualAuthenticationForceTimezone")
	private int DualAuthenticationForceTimezone;
	
	@Column(name = "DualAuthenticationImmunityTimezone")
	private int DualAuthenticationImmunityTimezone;
	
	@Column(name = "DualAuthenticationTimezoneIsEnabled")
	private Boolean DualAuthenticationTimezoneIsEnabled;

	public int getiEmployeeNum() {
		return iEmployeeNum;
	}

	public void setiEmployeeNum(int iEmployeeNum) {
		this.iEmployeeNum = iEmployeeNum;
	}

	public String gettFirstName() {
		return tFirstName;
	}

	public void settFirstName(String tFirstName) {
		this.tFirstName = tFirstName;
	}

	public String gettMiddleName() {
		return tMiddleName;
	}

	public void settMiddleName(String tMiddleName) {
		this.tMiddleName = tMiddleName;
	}

	public String gettLastName() {
		return tLastName;
	}

	public void settLastName(String tLastName) {
		this.tLastName = tLastName;
	}

	public int getIdDepartment() {
		return IdDepartment;
	}

	public void setIdDepartment(int idDepartment) {
		IdDepartment = idDepartment;
	}

	public String gettAddress() {
		return tAddress;
	}

	public void settAddress(String tAddress) {
		this.tAddress = tAddress;
	}

	public Date getDtEmpDate() {
		return dtEmpDate;
	}

	public void setDtEmpDate(Date dtEmpDate) {
		this.dtEmpDate = dtEmpDate;
	}

	public String gettEmail() {
		return tEmail;
	}

	public void settEmail(String tEmail) {
		this.tEmail = tEmail;
	}

	public String gettTel() {
		return tTel;
	}

	public void settTel(String tTel) {
		this.tTel = tTel;
	}

	public String gettCodePIN() {
		return tCodePIN;
	}

	public void settCodePIN(String tCodePIN) {
		this.tCodePIN = tCodePIN;
	}

	public int getIdAccessGroup() {
		return IdAccessGroup;
	}

	public void setIdAccessGroup(int idAccessGroup) {
		IdAccessGroup = idAccessGroup;
	}

	public Date getDtStartDate() {
		return dtStartDate;
	}

	public void setDtStartDate(Date dtStartDate) {
		this.dtStartDate = dtStartDate;
	}

	public Date getDtStopDate() {
		return dtStopDate;
	}

	public void setDtStopDate(Date dtStopDate) {
		this.dtStopDate = dtStopDate;
	}

	public Boolean getbValidDate() {
		return bValidDate;
	}

	public void setbValidDate(Boolean bValidDate) {
		this.bValidDate = bValidDate;
	}

	public String gettFax() {
		return tFax;
	}

	public void settFax(String tFax) {
		this.tFax = tFax;
	}

	public String gettMobile() {
		return tMobile;
	}

	public void settMobile(String tMobile) {
		this.tMobile = tMobile;
	}

	public String gettPosition() {
		return tPosition;
	}

	public void settPosition(String tPosition) {
		this.tPosition = tPosition;
	}

	public String gettCar() {
		return tCar;
	}

	public void settCar(String tCar) {
		this.tCar = tCar;
	}

	public String gettNotes() {
		return tNotes;
	}

	public void settNotes(String tNotes) {
		this.tNotes = tNotes;
	}

	public Boolean getbExtended() {
		return bExtended;
	}

	public void setbExtended(Boolean bExtended) {
		this.bExtended = bExtended;
	}

	public Boolean getbHandicap() {
		return bHandicap;
	}

	public void setbHandicap(Boolean bHandicap) {
		this.bHandicap = bHandicap;
	}

	public String gettHomeTel() {
		return tHomeTel;
	}

	public void settHomeTel(String tHomeTel) {
		this.tHomeTel = tHomeTel;
	}

	public Float getvColor() {
		return vColor;
	}

	public void setvColor(Float vColor) {
		this.vColor = vColor;
	}

	public Boolean getbAntpImmun() {
		return bAntpImmun;
	}

	public void setbAntpImmun(Boolean bAntpImmun) {
		this.bAntpImmun = bAntpImmun;
	}

	public String getImgPicture() {
		return imgPicture;
	}

	public void setImgPicture(String imgPicture) {
		this.imgPicture = imgPicture;
	}

	public int getIdTimeGroup() {
		return IdTimeGroup;
	}

	public void setIdTimeGroup(int idTimeGroup) {
		IdTimeGroup = idTimeGroup;
	}

	public int getIdOutputsGroup() {
		return IdOutputsGroup;
	}

	public void setIdOutputsGroup(int idOutputsGroup) {
		IdOutputsGroup = idOutputsGroup;
	}

	public Boolean getbMasterUser() {
		return bMasterUser;
	}

	public void setbMasterUser(Boolean bMasterUser) {
		this.bMasterUser = bMasterUser;
	}

	public int getiCounter() {
		return iCounter;
	}

	public void setiCounter(int iCounter) {
		this.iCounter = iCounter;
	}

	public Boolean getbNewCounter() {
		return bNewCounter;
	}

	public void setbNewCounter(Boolean bNewCounter) {
		this.bNewCounter = bNewCounter;
	}

	public int getEmpNumCompany() {
		return EmpNumCompany;
	}

	public void setEmpNumCompany(int empNumCompany) {
		EmpNumCompany = empNumCompany;
	}

	public Boolean getbEnabledCount() {
		return bEnabledCount;
	}

	public void setbEnabledCount(Boolean bEnabledCount) {
		this.bEnabledCount = bEnabledCount;
	}

	public Boolean getbAccessDenied() {
		return bAccessDenied;
	}

	public void setbAccessDenied(Boolean bAccessDenied) {
		this.bAccessDenied = bAccessDenied;
	}

	public int getiVisitorUser() {
		return iVisitorUser;
	}

	public void setiVisitorUser(int iVisitorUser) {
		this.iVisitorUser = iVisitorUser;
	}

	public int getiVisitorDepartment() {
		return iVisitorDepartment;
	}

	public void setiVisitorDepartment(int iVisitorDepartment) {
		this.iVisitorDepartment = iVisitorDepartment;
	}

	public String gettVisitorUser() {
		return tVisitorUser;
	}

	public void settVisitorUser(String tVisitorUser) {
		this.tVisitorUser = tVisitorUser;
	}

	public int getiVisitorEnableArea() {
		return iVisitorEnableArea;
	}

	public void setiVisitorEnableArea(int iVisitorEnableArea) {
		this.iVisitorEnableArea = iVisitorEnableArea;
	}

	public Boolean getbVisitDate() {
		return bVisitDate;
	}

	public void setbVisitDate(Boolean bVisitDate) {
		this.bVisitDate = bVisitDate;
	}

	public Date getDtVisitDateTime() {
		return dtVisitDateTime;
	}

	public void setDtVisitDateTime(Date dtVisitDateTime) {
		this.dtVisitDateTime = dtVisitDateTime;
	}

	public String gettVisitorSpecialID() {
		return tVisitorSpecialID;
	}

	public void settVisitorSpecialID(String tVisitorSpecialID) {
		this.tVisitorSpecialID = tVisitorSpecialID;
	}

	public String gettEmailAddress() {
		return tEmailAddress;
	}

	public void settEmailAddress(String tEmailAddress) {
		this.tEmailAddress = tEmailAddress;
	}

	public String gettEmailTo() {
		return tEmailTo;
	}

	public void settEmailTo(String tEmailTo) {
		this.tEmailTo = tEmailTo;
	}

	public String gettEmailSubject() {
		return tEmailSubject;
	}

	public void settEmailSubject(String tEmailSubject) {
		this.tEmailSubject = tEmailSubject;
	}

	public String gettEmailMsg() {
		return tEmailMsg;
	}

	public void settEmailMsg(String tEmailMsg) {
		this.tEmailMsg = tEmailMsg;
	}

	public int getbColorA() {
		return bColorA;
	}

	public void setbColorA(int bColorA) {
		this.bColorA = bColorA;
	}

	public int getbColorR() {
		return bColorR;
	}

	public void setbColorR(int bColorR) {
		this.bColorR = bColorR;
	}

	public int getbColorG() {
		return bColorG;
	}

	public void setbColorG(int bColorG) {
		this.bColorG = bColorG;
	}

	public int getbColorB() {
		return bColorB;
	}

	public void setbColorB(int bColorB) {
		this.bColorB = bColorB;
	}

	public String gettPhotoFile() {
		return tPhotoFile;
	}

	public void settPhotoFile(String tPhotoFile) {
		this.tPhotoFile = tPhotoFile;
	}

	public int geteVisitorDisable() {
		return eVisitorDisable;
	}

	public void seteVisitorDisable(int eVisitorDisable) {
		this.eVisitorDisable = eVisitorDisable;
	}

	public Boolean getbHLXArm() {
		return bHLXArm;
	}

	public void setbHLXArm(Boolean bHLXArm) {
		this.bHLXArm = bHLXArm;
	}

	public String gettIdentification() {
		return tIdentification;
	}

	public void settIdentification(String tIdentification) {
		this.tIdentification = tIdentification;
	}

	public String gettCodePINDuress() {
		return tCodePINDuress;
	}

	public void settCodePINDuress(String tCodePINDuress) {
		this.tCodePINDuress = tCodePINDuress;
	}

	public int getwParkingSubGroup() {
		return wParkingSubGroup;
	}

	public void setwParkingSubGroup(int wParkingSubGroup) {
		this.wParkingSubGroup = wParkingSubGroup;
	}

	public int getwCardAndCardGroup() {
		return wCardAndCardGroup;
	}

	public void setwCardAndCardGroup(int wCardAndCardGroup) {
		this.wCardAndCardGroup = wCardAndCardGroup;
	}

	public int getiAntipassbackImmunity() {
		return iAntipassbackImmunity;
	}

	public void setiAntipassbackImmunity(int iAntipassbackImmunity) {
		this.iAntipassbackImmunity = iAntipassbackImmunity;
	}

	public Boolean getbInterlockGroupImmunity() {
		return bInterlockGroupImmunity;
	}

	public void setbInterlockGroupImmunity(Boolean bInterlockGroupImmunity) {
		this.bInterlockGroupImmunity = bInterlockGroupImmunity;
	}

	public Boolean getbEmailNotifications() {
		return bEmailNotifications;
	}

	public void setbEmailNotifications(Boolean bEmailNotifications) {
		this.bEmailNotifications = bEmailNotifications;
	}

	public int getDualAuthenticationForceTimezone() {
		return DualAuthenticationForceTimezone;
	}

	public void setDualAuthenticationForceTimezone(int dualAuthenticationForceTimezone) {
		DualAuthenticationForceTimezone = dualAuthenticationForceTimezone;
	}

	public int getDualAuthenticationImmunityTimezone() {
		return DualAuthenticationImmunityTimezone;
	}

	public void setDualAuthenticationImmunityTimezone(int dualAuthenticationImmunityTimezone) {
		DualAuthenticationImmunityTimezone = dualAuthenticationImmunityTimezone;
	}

	public Boolean getDualAuthenticationTimezoneIsEnabled() {
		return DualAuthenticationTimezoneIsEnabled;
	}

	public void setDualAuthenticationTimezoneIsEnabled(Boolean dualAuthenticationTimezoneIsEnabled) {
		DualAuthenticationTimezoneIsEnabled = dualAuthenticationTimezoneIsEnabled;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + DualAuthenticationForceTimezone;
		result = prime * result + DualAuthenticationImmunityTimezone;
		result = prime * result
				+ ((DualAuthenticationTimezoneIsEnabled == null) ? 0 : DualAuthenticationTimezoneIsEnabled.hashCode());
		result = prime * result + EmpNumCompany;
		result = prime * result + IdAccessGroup;
		result = prime * result + IdDepartment;
		result = prime * result + IdOutputsGroup;
		result = prime * result + IdTimeGroup;
		result = prime * result + ((bAccessDenied == null) ? 0 : bAccessDenied.hashCode());
		result = prime * result + ((bAntpImmun == null) ? 0 : bAntpImmun.hashCode());
		result = prime * result + bColorA;
		result = prime * result + bColorB;
		result = prime * result + bColorG;
		result = prime * result + bColorR;
		result = prime * result + ((bEmailNotifications == null) ? 0 : bEmailNotifications.hashCode());
		result = prime * result + ((bEnabledCount == null) ? 0 : bEnabledCount.hashCode());
		result = prime * result + ((bExtended == null) ? 0 : bExtended.hashCode());
		result = prime * result + ((bHLXArm == null) ? 0 : bHLXArm.hashCode());
		result = prime * result + ((bHandicap == null) ? 0 : bHandicap.hashCode());
		result = prime * result + ((bInterlockGroupImmunity == null) ? 0 : bInterlockGroupImmunity.hashCode());
		result = prime * result + ((bMasterUser == null) ? 0 : bMasterUser.hashCode());
		result = prime * result + ((bNewCounter == null) ? 0 : bNewCounter.hashCode());
		result = prime * result + ((bValidDate == null) ? 0 : bValidDate.hashCode());
		result = prime * result + ((bVisitDate == null) ? 0 : bVisitDate.hashCode());
		result = prime * result + ((dtEmpDate == null) ? 0 : dtEmpDate.hashCode());
		result = prime * result + ((dtStartDate == null) ? 0 : dtStartDate.hashCode());
		result = prime * result + ((dtStopDate == null) ? 0 : dtStopDate.hashCode());
		result = prime * result + ((dtVisitDateTime == null) ? 0 : dtVisitDateTime.hashCode());
		result = prime * result + eVisitorDisable;
		result = prime * result + iAntipassbackImmunity;
		result = prime * result + iCounter;
		result = prime * result + iEmployeeNum;
		result = prime * result + iVisitorDepartment;
		result = prime * result + iVisitorEnableArea;
		result = prime * result + iVisitorUser;
		result = prime * result + ((imgPicture == null) ? 0 : imgPicture.hashCode());
		result = prime * result + ((tAddress == null) ? 0 : tAddress.hashCode());
		result = prime * result + ((tCar == null) ? 0 : tCar.hashCode());
		result = prime * result + ((tCodePIN == null) ? 0 : tCodePIN.hashCode());
		result = prime * result + ((tCodePINDuress == null) ? 0 : tCodePINDuress.hashCode());
		result = prime * result + ((tEmail == null) ? 0 : tEmail.hashCode());
		result = prime * result + ((tEmailAddress == null) ? 0 : tEmailAddress.hashCode());
		result = prime * result + ((tEmailMsg == null) ? 0 : tEmailMsg.hashCode());
		result = prime * result + ((tEmailSubject == null) ? 0 : tEmailSubject.hashCode());
		result = prime * result + ((tEmailTo == null) ? 0 : tEmailTo.hashCode());
		result = prime * result + ((tFax == null) ? 0 : tFax.hashCode());
		result = prime * result + ((tFirstName == null) ? 0 : tFirstName.hashCode());
		result = prime * result + ((tHomeTel == null) ? 0 : tHomeTel.hashCode());
		result = prime * result + ((tIdentification == null) ? 0 : tIdentification.hashCode());
		result = prime * result + ((tLastName == null) ? 0 : tLastName.hashCode());
		result = prime * result + ((tMiddleName == null) ? 0 : tMiddleName.hashCode());
		result = prime * result + ((tMobile == null) ? 0 : tMobile.hashCode());
		result = prime * result + ((tNotes == null) ? 0 : tNotes.hashCode());
		result = prime * result + ((tPhotoFile == null) ? 0 : tPhotoFile.hashCode());
		result = prime * result + ((tPosition == null) ? 0 : tPosition.hashCode());
		result = prime * result + ((tTel == null) ? 0 : tTel.hashCode());
		result = prime * result + ((tVisitorSpecialID == null) ? 0 : tVisitorSpecialID.hashCode());
		result = prime * result + ((tVisitorUser == null) ? 0 : tVisitorUser.hashCode());
		result = prime * result + ((vColor == null) ? 0 : vColor.hashCode());
		result = prime * result + wCardAndCardGroup;
		result = prime * result + wParkingSubGroup;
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
		VehicleEmployee other = (VehicleEmployee) obj;
		if (DualAuthenticationForceTimezone != other.DualAuthenticationForceTimezone)
			return false;
		if (DualAuthenticationImmunityTimezone != other.DualAuthenticationImmunityTimezone)
			return false;
		if (DualAuthenticationTimezoneIsEnabled == null) {
			if (other.DualAuthenticationTimezoneIsEnabled != null)
				return false;
		} else if (!DualAuthenticationTimezoneIsEnabled.equals(other.DualAuthenticationTimezoneIsEnabled))
			return false;
		if (EmpNumCompany != other.EmpNumCompany)
			return false;
		if (IdAccessGroup != other.IdAccessGroup)
			return false;
		if (IdDepartment != other.IdDepartment)
			return false;
		if (IdOutputsGroup != other.IdOutputsGroup)
			return false;
		if (IdTimeGroup != other.IdTimeGroup)
			return false;
		if (bAccessDenied == null) {
			if (other.bAccessDenied != null)
				return false;
		} else if (!bAccessDenied.equals(other.bAccessDenied))
			return false;
		if (bAntpImmun == null) {
			if (other.bAntpImmun != null)
				return false;
		} else if (!bAntpImmun.equals(other.bAntpImmun))
			return false;
		if (bColorA != other.bColorA)
			return false;
		if (bColorB != other.bColorB)
			return false;
		if (bColorG != other.bColorG)
			return false;
		if (bColorR != other.bColorR)
			return false;
		if (bEmailNotifications == null) {
			if (other.bEmailNotifications != null)
				return false;
		} else if (!bEmailNotifications.equals(other.bEmailNotifications))
			return false;
		if (bEnabledCount == null) {
			if (other.bEnabledCount != null)
				return false;
		} else if (!bEnabledCount.equals(other.bEnabledCount))
			return false;
		if (bExtended == null) {
			if (other.bExtended != null)
				return false;
		} else if (!bExtended.equals(other.bExtended))
			return false;
		if (bHLXArm == null) {
			if (other.bHLXArm != null)
				return false;
		} else if (!bHLXArm.equals(other.bHLXArm))
			return false;
		if (bHandicap == null) {
			if (other.bHandicap != null)
				return false;
		} else if (!bHandicap.equals(other.bHandicap))
			return false;
		if (bInterlockGroupImmunity == null) {
			if (other.bInterlockGroupImmunity != null)
				return false;
		} else if (!bInterlockGroupImmunity.equals(other.bInterlockGroupImmunity))
			return false;
		if (bMasterUser == null) {
			if (other.bMasterUser != null)
				return false;
		} else if (!bMasterUser.equals(other.bMasterUser))
			return false;
		if (bNewCounter == null) {
			if (other.bNewCounter != null)
				return false;
		} else if (!bNewCounter.equals(other.bNewCounter))
			return false;
		if (bValidDate == null) {
			if (other.bValidDate != null)
				return false;
		} else if (!bValidDate.equals(other.bValidDate))
			return false;
		if (bVisitDate == null) {
			if (other.bVisitDate != null)
				return false;
		} else if (!bVisitDate.equals(other.bVisitDate))
			return false;
		if (dtEmpDate == null) {
			if (other.dtEmpDate != null)
				return false;
		} else if (!dtEmpDate.equals(other.dtEmpDate))
			return false;
		if (dtStartDate == null) {
			if (other.dtStartDate != null)
				return false;
		} else if (!dtStartDate.equals(other.dtStartDate))
			return false;
		if (dtStopDate == null) {
			if (other.dtStopDate != null)
				return false;
		} else if (!dtStopDate.equals(other.dtStopDate))
			return false;
		if (dtVisitDateTime == null) {
			if (other.dtVisitDateTime != null)
				return false;
		} else if (!dtVisitDateTime.equals(other.dtVisitDateTime))
			return false;
		if (eVisitorDisable != other.eVisitorDisable)
			return false;
		if (iAntipassbackImmunity != other.iAntipassbackImmunity)
			return false;
		if (iCounter != other.iCounter)
			return false;
		if (iEmployeeNum != other.iEmployeeNum)
			return false;
		if (iVisitorDepartment != other.iVisitorDepartment)
			return false;
		if (iVisitorEnableArea != other.iVisitorEnableArea)
			return false;
		if (iVisitorUser != other.iVisitorUser)
			return false;
		if (imgPicture == null) {
			if (other.imgPicture != null)
				return false;
		} else if (!imgPicture.equals(other.imgPicture))
			return false;
		if (tAddress == null) {
			if (other.tAddress != null)
				return false;
		} else if (!tAddress.equals(other.tAddress))
			return false;
		if (tCar == null) {
			if (other.tCar != null)
				return false;
		} else if (!tCar.equals(other.tCar))
			return false;
		if (tCodePIN == null) {
			if (other.tCodePIN != null)
				return false;
		} else if (!tCodePIN.equals(other.tCodePIN))
			return false;
		if (tCodePINDuress == null) {
			if (other.tCodePINDuress != null)
				return false;
		} else if (!tCodePINDuress.equals(other.tCodePINDuress))
			return false;
		if (tEmail == null) {
			if (other.tEmail != null)
				return false;
		} else if (!tEmail.equals(other.tEmail))
			return false;
		if (tEmailAddress == null) {
			if (other.tEmailAddress != null)
				return false;
		} else if (!tEmailAddress.equals(other.tEmailAddress))
			return false;
		if (tEmailMsg == null) {
			if (other.tEmailMsg != null)
				return false;
		} else if (!tEmailMsg.equals(other.tEmailMsg))
			return false;
		if (tEmailSubject == null) {
			if (other.tEmailSubject != null)
				return false;
		} else if (!tEmailSubject.equals(other.tEmailSubject))
			return false;
		if (tEmailTo == null) {
			if (other.tEmailTo != null)
				return false;
		} else if (!tEmailTo.equals(other.tEmailTo))
			return false;
		if (tFax == null) {
			if (other.tFax != null)
				return false;
		} else if (!tFax.equals(other.tFax))
			return false;
		if (tFirstName == null) {
			if (other.tFirstName != null)
				return false;
		} else if (!tFirstName.equals(other.tFirstName))
			return false;
		if (tHomeTel == null) {
			if (other.tHomeTel != null)
				return false;
		} else if (!tHomeTel.equals(other.tHomeTel))
			return false;
		if (tIdentification == null) {
			if (other.tIdentification != null)
				return false;
		} else if (!tIdentification.equals(other.tIdentification))
			return false;
		if (tLastName == null) {
			if (other.tLastName != null)
				return false;
		} else if (!tLastName.equals(other.tLastName))
			return false;
		if (tMiddleName == null) {
			if (other.tMiddleName != null)
				return false;
		} else if (!tMiddleName.equals(other.tMiddleName))
			return false;
		if (tMobile == null) {
			if (other.tMobile != null)
				return false;
		} else if (!tMobile.equals(other.tMobile))
			return false;
		if (tNotes == null) {
			if (other.tNotes != null)
				return false;
		} else if (!tNotes.equals(other.tNotes))
			return false;
		if (tPhotoFile == null) {
			if (other.tPhotoFile != null)
				return false;
		} else if (!tPhotoFile.equals(other.tPhotoFile))
			return false;
		if (tPosition == null) {
			if (other.tPosition != null)
				return false;
		} else if (!tPosition.equals(other.tPosition))
			return false;
		if (tTel == null) {
			if (other.tTel != null)
				return false;
		} else if (!tTel.equals(other.tTel))
			return false;
		if (tVisitorSpecialID == null) {
			if (other.tVisitorSpecialID != null)
				return false;
		} else if (!tVisitorSpecialID.equals(other.tVisitorSpecialID))
			return false;
		if (tVisitorUser == null) {
			if (other.tVisitorUser != null)
				return false;
		} else if (!tVisitorUser.equals(other.tVisitorUser))
			return false;
		if (vColor == null) {
			if (other.vColor != null)
				return false;
		} else if (!vColor.equals(other.vColor))
			return false;
		if (wCardAndCardGroup != other.wCardAndCardGroup)
			return false;
		if (wParkingSubGroup != other.wParkingSubGroup)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleEmployee [iEmployeeNum=" + iEmployeeNum + ", tFirstName=" + tFirstName + ", tMiddleName="
				+ tMiddleName + ", tLastName=" + tLastName + ", IdDepartment=" + IdDepartment + ", tAddress=" + tAddress
				+ ", dtEmpDate=" + dtEmpDate + ", tEmail=" + tEmail + ", tTel=" + tTel + ", tCodePIN=" + tCodePIN
				+ ", IdAccessGroup=" + IdAccessGroup + ", dtStartDate=" + dtStartDate + ", dtStopDate=" + dtStopDate
				+ ", bValidDate=" + bValidDate + ", tFax=" + tFax + ", tMobile=" + tMobile + ", tPosition=" + tPosition
				+ ", tCar=" + tCar + ", tNotes=" + tNotes + ", bExtended=" + bExtended + ", bHandicap=" + bHandicap
				+ ", tHomeTel=" + tHomeTel + ", vColor=" + vColor + ", bAntpImmun=" + bAntpImmun + ", imgPicture="
				+ imgPicture + ", IdTimeGroup=" + IdTimeGroup + ", IdOutputsGroup=" + IdOutputsGroup + ", bMasterUser="
				+ bMasterUser + ", iCounter=" + iCounter + ", bNewCounter=" + bNewCounter + ", EmpNumCompany="
				+ EmpNumCompany + ", bEnabledCount=" + bEnabledCount + ", bAccessDenied=" + bAccessDenied
				+ ", iVisitorUser=" + iVisitorUser + ", iVisitorDepartment=" + iVisitorDepartment + ", tVisitorUser="
				+ tVisitorUser + ", iVisitorEnableArea=" + iVisitorEnableArea + ", bVisitDate=" + bVisitDate
				+ ", dtVisitDateTime=" + dtVisitDateTime + ", tVisitorSpecialID=" + tVisitorSpecialID
				+ ", tEmailAddress=" + tEmailAddress + ", tEmailTo=" + tEmailTo + ", tEmailSubject=" + tEmailSubject
				+ ", tEmailMsg=" + tEmailMsg + ", bColorA=" + bColorA + ", bColorR=" + bColorR + ", bColorG=" + bColorG
				+ ", bColorB=" + bColorB + ", tPhotoFile=" + tPhotoFile + ", eVisitorDisable=" + eVisitorDisable
				+ ", bHLXArm=" + bHLXArm + ", tIdentification=" + tIdentification + ", tCodePINDuress=" + tCodePINDuress
				+ ", wParkingSubGroup=" + wParkingSubGroup + ", wCardAndCardGroup=" + wCardAndCardGroup
				+ ", iAntipassbackImmunity=" + iAntipassbackImmunity + ", bInterlockGroupImmunity="
				+ bInterlockGroupImmunity + ", bEmailNotifications=" + bEmailNotifications
				+ ", DualAuthenticationForceTimezone=" + DualAuthenticationForceTimezone
				+ ", DualAuthenticationImmunityTimezone=" + DualAuthenticationImmunityTimezone
				+ ", DualAuthenticationTimezoneIsEnabled=" + DualAuthenticationTimezoneIsEnabled + "]";
	}

	
	
	
	

}
