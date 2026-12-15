import { Component, OnInit } from '@angular/core';
import { RagVehicleparametersServices } from '../../services/ragvehicleparameters.services';
import { RagVehicleParameters } from '../../models/ragvehicleparameters.model';
import { RagVehicleinspectionmasterServices } from '../../services/ragvehicleinspectionmaster.service'
import { RagVehicleInspectionParameterServices } from '../../services/ragvehicleinspectionparameter.service'
import { RagVehicleInspectionmaster, RagVehicleInspectionmasterModel } from '../../models/ragvehicleinspectionmaster.model';
import { RagVehicleInspectionParameter } from '../../models/ragvehicleinspectionparameter.model';
import { RagVehicleInspection, RagVehicleInspectionmodel } from '../../models/ragvehicleinspection.model'
import { MessageService } from 'primeng/api';
import { VehicleRegistrationModel } from 'src/app/vehicle/models/vehicleregistration.model';
import { VehicleRegistrationService } from 'src/app/vehicle/services/vehicleregistration.service';
import { RagInspectionServices } from 'src/app/vehicle/services/raginspection.services';
import { Select2Data, Select2UpdateEvent } from 'ng-select2-component';
import { DIR_DOCUMENT } from '@angular/cdk/bidi';
import { AuthService } from '../../../auth.service';
declare var $: any;
@Component({
  selector: 'app-vehicleinspection',
  templateUrl: './vehicleinspection.component.html',
  styleUrls: ['./vehicleinspection.component.css']
})
export class VehicleinspectionComponent implements OnInit {

  parameterheader: RagVehicleParameters;
  parameterheaderlst: Array<RagVehicleParameters>;
  parameterlst: RagVehicleInspectionmaster[] = [];
  inparameterslst: RagVehicleInspectionParameter[] = [];
  headerdiscription = ""; headerId = 0;
  inmasterlst: RagVehicleInspectionmasterModel[] = [];
  inspectionlst: RagVehicleInspectionmodel[] = [];
  effectiveDate = new Date(); submitted = false; minimumDate = new Date();
  regNolst: Array<VehicleRegistrationModel>; vehicleRegId = 0;
  inerorinspectionlst: RagVehicleInspectionmodel[] = [];
  MasterlatestRecord: RagVehicleInspectionmaster;
  totalmaxmarks = 0; totalobtainedmarks = 0;
  yearcounter = []; //value1=0;
  selyear = 0; selperiod = "";
  regData: Select2Data[] = [];

  constructor(private registrationService: VehicleRegistrationService, private parameterService: RagVehicleparametersServices, private masterSrvice: RagVehicleinspectionmasterServices, private inspectionParameterSerive: RagVehicleInspectionParameterServices, private messageService: MessageService, private ragInspectionService: RagInspectionServices, private authService: AuthService) {
    this.retrieveparamaters();
    this.retrieveRegistraiondetails();
    var oldyear = this.minimumDate.getFullYear() - 10;
    for (let i = 0; i < 20; i++) {
      this.yearcounter.push(oldyear + i);
    }
    //$("#vehicleRegId").select2();
    //$("#vehicleRegId").select2();
  }

  ngOnInit() {

  }

  retrieveparamaters() {
    this.parameterService.getallVehicleparameters().subscribe((response: any) => {
      this.parameterheaderlst = response; 
      if (this.parameterheaderlst.length > 0) {
        this.GetParameters(this.parameterheaderlst[0]);

      }

    });

  }
  update1(event: Select2UpdateEvent<string>) {
    this.vehicleRegId = Number(event.value);
  }
  getLatestRecord(pheaders: RagVehicleParameters) {

    this.masterSrvice.getlatestMasterRecord(pheaders.paramaterParentId).subscribe((response: any) => {
      if (response == null || response == undefined) {
        this.MasterlatestRecord = new RagVehicleInspectionmaster();
      } else {

        this.MasterlatestRecord = response;
      }
      console.log(this.MasterlatestRecord);
    });
  }
  retrieveRegistraiondetails() {
    var unitID = this.authService.getUser().unitId;
    this.registrationService.getDetailsByUnitID(unitID).subscribe((response: any) => {
      this.regNolst = response;
      var nolst = new Array();
      this.regNolst.forEach(reg => {
        nolst.push({ value: reg.vehicleRegId, label: reg.vehicleRegNo });
      });
      this.regData = nolst;
    });
  }
  GetParameters(pheaders: RagVehicleParameters) {
    // this.getLatestRecord(pheaders);
    var gethours = new Date().getHours();
    this.headerdiscription = pheaders.description; this.headerId = pheaders.paramaterParentId
    this.inspectionlst = []; this.totalmaxmarks = 0; this.totalobtainedmarks = 0; this.inparameterslst = [];
    //this.vehicleRegId = 0;this.effectiveDate = null;
    if (this.submitted == false) {
      this.inspectionParameterSerive.getallDetailsbyPramaterId(pheaders.paramaterParentId).subscribe((response: any) => {
        
        this.inparameterslst = response;
        var cudate = new Date();
        this.masterSrvice.getallDetailsbyPramaterId(this.headerId).subscribe((result: any) => {
          this.inmasterlst = result;
          console.log(result); this.totalmaxmarks = 0; this.totalobtainedmarks = 0;
          this.inparameterslst.forEach(para => {
            var flag = true;
            this.inmasterlst.forEach(data => {
              if (data.inspectionParameterId == para.inspectionParameterId && para.isActive == true) {
                flag = false;
                this.inspectionlst.push({ inspectionId: 0, parameterParentName: para.inspectionParameterName, inspectionMasterId: data.inspectionMasterId, maxMarks: data.maxMarks, obtained: 0, sno: 1, remarks: "", editing: gethours > 6 ? true : false, notapplicable: false });
              }
            });
            if (flag == true && para.isActive == true) {
              this.inspectionlst.push({ inspectionId: 0, parameterParentName: para.inspectionParameterName, inspectionMasterId: 0, maxMarks: 0, obtained: 0, sno: 1, remarks: "", editing: gethours > 6 ? true : false, notapplicable: false });
            }
          });
          this.inspectionlst.forEach(data => {
            this.totalmaxmarks += data.maxMarks;
            this.totalobtainedmarks += data.obtained;

          });

        });

      });
    }
    else {
      this.GetParameterByeffectiveDate();
    }

  }
  GetParameterByeffectiveDate() {

    var effetdate = this.formatDate(this.effectiveDate);
    if (this.headerId != 0 && this.vehicleRegId != 0 && this.selyear != 0 && this.selperiod != "") {
      this.inerorinspectionlst = []; this.inparameterslst = []; this.inmasterlst = []; this.totalmaxmarks = 0; this.totalobtainedmarks = 0;
      this.inspectionlst = [];
      this.inspectionParameterSerive.getallDetailsbyPramaterId(this.headerId).subscribe((paradata: any) => {
        //console.log(paradata);
        this.inparameterslst = paradata;
        this.masterSrvice.getallDetailsbyPramaterId(this.headerId).subscribe((result: any) => {
          this.inmasterlst = result;
          this.ragInspectionService.GetInspectionlstByVehicleRegId(this.headerId, this.vehicleRegId, this.selyear, this.selperiod).subscribe((response: any) => {
            this.inerorinspectionlst = response;
            if (response.length > 0) {
              this.inparameterslst.forEach(para => {
                var flag = true;
                this.inmasterlst.forEach(data => {
                  if (data.inspectionParameterId == para.inspectionParameterId && para.isActive == true) {
                    flag = false; var inflag = true;
                    this.inerorinspectionlst.forEach(element => {
                      if (element.inspectionMasterId == data.inspectionMasterId) {
                        inflag = false;
                        this.inspectionlst.push({ inspectionId: element.inspectionId, parameterParentName: para.inspectionParameterName, inspectionMasterId: data.inspectionMasterId, maxMarks: data.maxMarks, obtained: element.obtained, sno: 1, remarks: element.remarks, editing: false, notapplicable: element.notapplicable });
                      }
                    });
                    if (inflag == true) {
                      this.inspectionlst.push({ inspectionId: 0, parameterParentName: para.inspectionParameterName, inspectionMasterId: data.inspectionMasterId, maxMarks: data.maxMarks, obtained: 0, sno: 1, remarks: "", editing: false, notapplicable: false });
                    }
                  }
                });
                if (flag == true && para.isActive == true) {
                  this.inspectionlst.push({ inspectionId: 0, parameterParentName: para.inspectionParameterName, inspectionMasterId: 0, maxMarks: 0, obtained: 0, sno: 1, remarks: "", editing: false, notapplicable: false });
                }
              });
            }
            else {
              this.inparameterslst.forEach(para => {
                var flag = true;
                this.inmasterlst.forEach(data => {
                  if (data.inspectionParameterId == para.inspectionParameterId && para.isActive == true) {
                    flag = false;
                    this.inspectionlst.push({ inspectionId: 0, parameterParentName: para.inspectionParameterName, inspectionMasterId: data.inspectionMasterId, maxMarks: data.maxMarks, obtained: 0, sno: 1, remarks: "", editing: false, notapplicable: false });
                  }
                });
                if (flag == true && para.isActive == true) {
                  this.inspectionlst.push({ inspectionId: 0, parameterParentName: para.inspectionParameterName, inspectionMasterId: 0, maxMarks: 0, obtained: 0, sno: 1, remarks: "", editing: false, notapplicable: false });
                }
              });
            }
            this.inspectionlst.forEach(data => {
              this.totalmaxmarks += data.maxMarks;
              this.totalobtainedmarks += data.obtained;

            });
          });
        });
      });
      this.submitted = true;
    }
  }
  Saveinterior() {
    if (this.effectiveDate != null && this.vehicleRegId != 0 && this.selperiod != "" && this.selyear != 0) {
      var interorcount = 0;
      this.inspectionlst.forEach(inspectioin => {
        if (inspectioin.inspectionMasterId != 0) {
          const newInspection = new RagVehicleInspection();
          newInspection.inspectionId = inspectioin.inspectionId;
          newInspection.inspectionMasterId = inspectioin.inspectionMasterId;
          newInspection.obtained = inspectioin.obtained;
          newInspection.vehicleRegId = this.vehicleRegId;
          newInspection.remarks = inspectioin.remarks;
          newInspection.effectiveDate = this.formatDate(this.effectiveDate);
          newInspection.notapplicable = inspectioin.notapplicable;
          newInspection.year = String(this.selyear);
          newInspection.period = String(this.selperiod);
          this.ragInspectionService.addvehicleInspectionRequest(newInspection).subscribe((response: any) => {
            interorcount++;
            if (this.inspectionlst.length == interorcount) {
              this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
              this.GetParameterByeffectiveDate();
            }
          });
        }
      });

    }


    else {
      this.messageService.add({ severity: 'error', summary: 'Please Select Effective Date and Bus No and Year and Period', detail: '', sticky: false });
    }
  }

  EditInspection(inspection: RagVehicleInspectionmodel) {
    inspection.editing = true;
  }
  formatDate(date) {
    var d = new Date(date),
      month = '' + (d.getMonth() + 1),
      day = '' + d.getDate(),
      year = d.getFullYear();

    if (month.length < 2)
      month = '0' + month;
    if (day.length < 2)
      day = '0' + day;

    return [year, month, day].join('-');
  }
  formreset() {
    if (this.effectiveDate != null) {
      this.GetParameterByeffectiveDate();
    }
    else { this.retrieveparamaters(); }
  }
  checkmaxMarks(inspection: RagVehicleInspectionmodel, val: number) {
    //alert(inspection.maxMarks);
    if (String(val) != "") {
      if (inspection.maxMarks >= val) {

      } else {
        this.messageService.add({ severity: 'error', summary: 'Obtained Score is not greater than Max Score', detail: '', sticky: false });
        inspection.obtained = 0;
      }
    }
  }
  changeStatusFilter(inspection: RagVehicleInspectionmodel) {
    //alert(inspection.notapplicable);
  }
}
