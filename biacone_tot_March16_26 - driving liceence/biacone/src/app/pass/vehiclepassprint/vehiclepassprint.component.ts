import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { ParameterService } from '../../admin/parameter.service';
import { Parameter } from '../../admin/models/parameter.model';
import { PassServices } from '../services/passgeneration.services';
import { PassModel, PassListModel, PassGenerationlistModel, PassVehiclePrintModel } from '../models/passgeneration.model';
import { Organization } from 'src/app/admin/models/organization.model';
import { OrganizationService } from 'src/app/admin/organization.service';
import { FirmRegistrationModel } from '../../vendor/models/firmregistration.model'
import { FirmRegistrationService } from '../../vendor/services/firmregistration.service';
import { VehicleOthersModel } from '../../vehicle/models/vehicleothers.model';
import { VehicleOthersService } from '../../vehicle/services/vehicleothers.services';
import { VehicleRegistrationService } from '../../vehicle/services/vehicleregistration.service';
import { VehicleRegistration } from '../../vehicle/models/vehicleregistration.model';
import { VehicleMastersService } from '../../vehicle/services/vehiclemasters.services';
import { PollutioncertificateService } from '../../vehicle/services/pollutioncertificate.service';
import { VehicleInsuranceService } from '../../vehicle/services/vehicleinsurance.service';
import { PollutionCertificateModel } from '../../vehicle/models/pollutioncertificate.model';
import { VehicleInsuranceModel } from '../../vehicle/models/vehicleinsurance.model';
import { VehicleMasterModel } from '../../vehicle/models/vehiclemasters.model';
import { VehiclePermitService } from 'src/app/vehicle/services/vehiclepermit.service';
import { VehicleFitnessService } from 'src/app/vehicle/services/vehiclefitness.service';
import { RoadTaxService } from 'src/app/vehicle/services/roadtax.service';
import { VehiclePermimodel } from 'src/app/vehicle/models/vehiclepermit.model';
import { VehicleFitnessModel } from 'src/app/vehicle/models/vehiclefitness.model';
import { RoadTaxmodel } from 'src/app/vehicle/models/roadtax.model';
@Component({
  selector: 'app-vehiclepassprint',
  templateUrl: './vehiclepassprint.component.html',
  styleUrls: ['./vehiclepassprint.component.css']
})
export class VehiclepassprintComponent implements OnInit {
  passprintlst: Array<PassVehiclePrintModel> = [];
  reglst: VehicleRegistration[] = [];
  pollutionlst: Array<PollutionCertificateModel> = [];
  insurancelst: Array<VehicleInsuranceModel> = [];
  vehiclemasterlst: VehicleMasterModel[] = [];
  orgCode = ""; vendorId = 0;
  value = ""; passGenId = ""; passData = new PassModel(); unticode = ""; passFor = 0; vendorname = ""; vehicleNo = "";
  drivername = ""; driveridproofNo = ""; driverPhoneNo = ""; vehicletype = "";
  optingdrivername = ""; optingdriveridproofNo = ""; optingdriverPhoneNo = ""; vendorphoneNo = ""; remarks = ""; manufacturingdate = "";
  pollutionDate = ""; InsuranceDate = ""; RegistrationDate = "";
  permitdetails: Array<VehiclePermimodel> = [];
  fitnessdetails: Array<VehicleFitnessModel> = [];
  roadtaxdetails: Array<RoadTaxmodel> = [];
  constructor(private router: Router, private route: ActivatedRoute, private orgService: OrganizationService, private PassService: PassServices, private firmegSerive: FirmRegistrationService, private vehicleotherServices: VehicleOthersService, private vehicleRegService: VehicleRegistrationService, private vehiclemasterServices: VehicleMastersService, private pollservice: PollutioncertificateService,
    private insurenceSerive: VehicleInsuranceService, private permitService: VehiclePermitService, private fitnessService: VehicleFitnessService, private roadTaxService: RoadTaxService,
    private authService: AuthService) {
    this.route.queryParams.subscribe(params => {
      this.passGenId = params["passId"];
      this.passFor = params["passFor"];
      this.vendorId = params["vendorId"];
      this.getVendor(params["vendorId"]);
      var ids = this.passGenId.split(',');
      for (var i = 0; i < ids.length; i++) {
        this.PassService.getPassgenId(Number(ids[i])).subscribe((response: PassModel) => {
          const PassPrint = new PassVehiclePrintModel();
          this.passData = response;
          PassPrint.value = response.barCodeId;
          PassPrint.workLocation = response.workLocation;
          PassPrint.passValidFromDate = response.passValidFromDate;
          PassPrint.passValidToDate = response.passValidToDate;
          PassPrint.passGenerationId = response.passGenerationId;
          var passId = response.passId;
          this.getOrganization(this.passData.unitID);
          //  this.getUserDetails(this.passData.passId);
          this.orgService.getOrganization(response.unitID).subscribe((orgresult: any) => {
            PassPrint.unticode = orgresult.orgCode;
            if (this.passFor == 4) {
              this.vehicleotherServices.getByVehicleOthersId(passId).subscribe((response: VehicleOthersModel) => {
                PassPrint.drivername = response.driverName;
                PassPrint.driveridproofNo = response.driverIdentityNo;
                PassPrint.driverPhoneNo = response.driverPhoneNo;
                PassPrint.optingdrivername = response.optingDriverName;
                PassPrint.optingdriveridproofNo = response.optingDriverIdentityNo;
                PassPrint.optingdriverPhoneNo = response.optingDriverPhoneNo;
                PassPrint.remarks = response.remarks;
                PassPrint.RegId = response.registrationId;
                this.vehicleRegService.getVehicleregistration(response.registrationId).subscribe((regData: VehicleRegistration) => {
                  PassPrint.vehicleNo = regData.vehicleRegNo;
                  PassPrint.manufacturingdate = regData.manufactureDate + "";
                  PassPrint.VehiclemasterId = regData.vehicleType;
                  this.passprintlst.push(PassPrint);
                });
                //this.getVendor(this.passData.vendorId);
              });
            };
          });
        });
      }
    });
  }


  ngOnInit() {
    this.getPollutionList();
    this.getInsurenceList();
    this.getVehicleTypelst();
    this.getvehiclePermit();
    this.getRoadTaxList();
    this.getFitnessList();
  }
  getOrganization(unitId: number) {
    // console.log('getOrganizationUnits');
    this.orgService.getOrganization(unitId).subscribe((response: any) => {
      this.orgCode = response.orgCode;
    });
  }
  getVehicleReglst() {
    var unitId = this.authService.getUser().unitId;
    this.vehicleRegService.getDetailsByUnitID(Number(unitId)).subscribe((regData: VehicleRegistration[]) => {
      this.reglst = regData;
    });
  }
  getVehicleTypelst() {
    this.vehiclemasterServices.getallVehicleMasterss().subscribe((masterData: any) => {
      this.vehiclemasterlst = masterData;
    });
  }
  getPollutionList() {
    this.pollservice.getPollutionbyVendorID(Number(this.vendorId)).subscribe((pollData: any) => {
      this.pollutionlst = pollData;
    });
  }
  getInsurenceList() {
    this.insurenceSerive.getVehicleinsurancebyVendorID(Number(this.vendorId)).subscribe((InsuranceData: any) => {
      this.insurancelst = InsuranceData;
    });
  }
  getvehiclePermit() {
    this.permitService.getVehiclePermitbyVendorID(Number(this.vendorId)).subscribe((response: any) => {
      this.permitdetails = response;
    });
  }
  getRoadTaxList() {
    this.roadTaxService.getVehicleRoadTaxbyVendorID(Number(this.vendorId)).subscribe((response: any) => {
      this.roadtaxdetails = response;
    });
  }

  getFitnessList() {
    this.fitnessService.getVehicleFitnessbyVendorID(Number(this.vendorId)).subscribe((response: any) => {
      this.fitnessdetails = response;
    });
  }

  getVendor(id: number) {
    this.firmegSerive.getfirmregistration(id).subscribe((response: FirmRegistrationModel) => {
      this.vendorname = response.shortName ? response.shortName : response.firmName;
      this.vendorphoneNo = response.contactNo;
    });
  }
  getpollutionDate(regId: number) {
    for (const data of this.pollutionlst) {
      if (data.vehicleRegId == regId) {
        return data.pollutionValidity;
      }
    }
  }
  getInsurenceDate(regId: number) {
    for (const data of this.insurancelst) {
      if (data.vehicleRegId == regId) {
        return data.insuranceValidUpto;
      }
    }
  }
  getFitnessDate(regId: number) {
    for (const data of this.fitnessdetails) {
      if (data.vehicleRegId == regId) {
        return data.fitnessValidity;
      }
    }
  }
  getRoadTaxDate(regId: number) {
    for (const data of this.roadtaxdetails) {
      if (data.vehicleRegId == regId) {
        return data.roadTaxValidity;
      }
    }
  }
  getVehicletype(typeid: string) {
    for (const data of this.vehiclemasterlst) {
      if (data.vehicleTypeID == Number(typeid)) {
        return data.vehicleType;
      }
    }
  }
  getUserDetails(id: number) {
    if (this.passFor == 4) {
      this.vehicleotherServices.getByVehicleOthersId(id).subscribe((response: VehicleOthersModel) => {
        this.drivername = response.driverName;
        this.driveridproofNo = response.driverIdentityNo;
        this.driverPhoneNo = response.driverPhoneNo;
        this.optingdrivername = response.optingDriverName;
        this.optingdriveridproofNo = response.optingDriverIdentityNo;
        this.optingdriverPhoneNo = response.optingDriverPhoneNo;
        this.remarks = response.remarks;
        this.vehicleRegService.getVehicleregistration(response.registrationId).subscribe((regData: VehicleRegistration) => {
          this.vehicleNo = regData.vehicleRegNo;
          this.manufacturingdate = regData.manufactureDate + "";
          this.vehiclemasterServices.getVehicleMasters(Number(regData.vehicleType)).subscribe((masterData: any) => {
            this.vehicletype = masterData.vehicleType;
          });

          this.insurenceSerive.getVehicleinsurancebyRegId(Number(response.registrationId)).subscribe((InsuranceData: any) => {
            this.InsuranceDate = InsuranceData.insuranceValidUpto + "";
          });
        });

      });
    }
  }
  back() {
    sessionStorage.setItem("passFor", this.passFor + "");
    sessionStorage.setItem("vendorId", this.vendorId + "");
    this.router.navigate(["passapprovallist"]);
  }
  Print() {
    // let printContents, popupWin;
    // printContents = document.getElementById('print-section').innerHTML;
    // popupWin = window.open();
    // popupWin.document.open();
    // popupWin.document.write(`
    //       <html>
    //         <head>
    //           <link rel="stylesheet" type="text/css" href="passprint.component.css">
    //         </head>
    //         <body onload="window.print();window.close()">${printContents}</body>
    //       </html>`
    // );
    // popupWin.document.close();


    $("#pagetitle").css("display", "none");
    $(".printPageButton").css("display", "none");
    $(".copyright").css("display", "none");
    $(".breakprint").css("height", "300px");
    window.print();
    $("#pagetitle").css("display", "block");
    $(".printPageButton").css("display", "block");
    $(".copyright").css("display", "block");
    $(".breakprint").css("height", "0px");
  }
  checkDevion(value: number) {
    value++;
    if (value % 3 == 0) {
      return true;
    } else {
      return false;
    }

  }
}

