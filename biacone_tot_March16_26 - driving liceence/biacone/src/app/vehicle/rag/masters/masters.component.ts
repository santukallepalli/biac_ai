import { Component, OnInit } from '@angular/core';
import { RagVehicleparametersServices } from '../../services/ragvehicleparameters.services';
import { RagVehicleParameters } from '../../models/ragvehicleparameters.model';
import { RagVehicleinspectionmasterServices } from '../../services/ragvehicleinspectionmaster.service'
import { RagVehicleInspectionParameterServices } from '../../services/ragvehicleinspectionparameter.service'
import { RagVehicleInspectionmaster, RagVehicleInspectionmasterModel } from '../../models/ragvehicleinspectionmaster.model';
import { RagVehicleInspectionParameter } from '../../models/ragvehicleinspectionparameter.model';
import { MessageService } from 'primeng/api';
import { PassThrough } from 'stream';

@Component({
  selector: 'app-masters',
  templateUrl: './masters.component.html',
  styleUrls: ['./masters.component.css']
})
export class MastersComponent implements OnInit {

  parameterheader: RagVehicleParameters;
  parameterheaderlst: Array<RagVehicleParameters>;
  parameterlst: RagVehicleInspectionmaster[] = [];
  backupparameterlst: RagVehicleInspectionmaster[] = [];
  MasterlatestRecord: RagVehicleInspectionmaster;
  inparameterslst: RagVehicleInspectionParameter[] = [];
  headerdiscription = ""; headerId: number;
  parmlstbydate: RagVehicleInspectionmasterModel[] = [];
  effectiveDate = new Date(); submiteffectiveDate = false;
  effectiveToDate: Date;
  minimumDate = new Date();
  totalmaxmarks = 0;
  constructor(private parameterService: RagVehicleparametersServices, private masterSrvice: RagVehicleinspectionmasterServices, private inspectionParameterSerive: RagVehicleInspectionParameterServices, private messageService: MessageService) {
    this.retrieveparamaters();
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
  GetParameters(pheaders: RagVehicleParameters) {
    this.parameterheader=pheaders;
    //this.getLatestRecord(pheaders);
    this.headerdiscription = pheaders.description; this.headerId = pheaders.paramaterParentId;
    this.inparameterslst = []; this.parameterlst = []; this.backupparameterlst = []; this.totalmaxmarks = 0;
    this.effectiveToDate = null;
    this.inspectionParameterSerive.getallDetailsbyPramaterId(pheaders.paramaterParentId).subscribe((response: any) => {
      this.inparameterslst = response;
      this.masterSrvice.getallDetailsbyPramaterId(pheaders.paramaterParentId).subscribe((result: any) => {
        this.parmlstbydate = result;
        console.log(result);
        if (result.length > 0) {
          this.inparameterslst.forEach(para => {
            var flag = true;
            this.parmlstbydate.forEach(data => {
              if (data.inspectionParameterId == para.inspectionParameterId && para.isActive == true) {
                flag = false;
                this.parameterlst.push({ "paramaterParentId": para.paramaterParentId, "maxMarks": data.maxMarks, "remarks": data.remarks, "parameterParentName": para.inspectionParameterName, "inspectionMasterId": data.inspectionMasterId, "effectiveDate": data.effectiveDate, "effectiveToDate": data.effectiveToDate, "isActive": true, "sno": 1, "inspectionParameterId": data.inspectionParameterId, "editing": false });
              }
            });
            if (flag == true && para.isActive == true) {
              this.parameterlst.push({ "paramaterParentId": para.paramaterParentId, "maxMarks": 0, "remarks": "", "parameterParentName": para.inspectionParameterName, "inspectionMasterId": 0, "effectiveDate": this.formatDate(new Date), "effectiveToDate": this.formatDate(new Date), "isActive": true, "sno": 1, "inspectionParameterId": para.inspectionParameterId, "editing": false });
            };
          });
        }
        else {
          this.inparameterslst.forEach(data => {
            if (data.isActive == true) {
              this.parameterlst.push({ "paramaterParentId": data.paramaterParentId, "maxMarks": 0, "remarks": "", "parameterParentName": data.inspectionParameterName, "inspectionMasterId": 0, "effectiveDate": this.formatDate(new Date), "effectiveToDate": this.formatDate(new Date), "isActive": true, "sno": 1, "inspectionParameterId": data.inspectionParameterId, "editing": false });
            };
          });
        }
        this.parameterlst.forEach(data => {
          this.totalmaxmarks += data.maxMarks;

        });
      });



    });

  }
  GetParameterByeffectiveDate() {
    var edate = this.formatDate(this.effectiveDate);
    var tdate = this.formatDate(this.effectiveToDate);
    this.submiteffectiveDate = true; this.parameterlst = []; this.backupparameterlst = []; this.totalmaxmarks = 0;
    this.masterSrvice.getParameterbyeffecfromto(edate, tdate, this.headerId).subscribe((response: any) => {
      
      if (response.length > 0) {
        this.parmlstbydate = response;
        this.inparameterslst.forEach(para => {
          var flag = true;
          this.parmlstbydate.forEach(data => {
            if (data.inspectionParameterId == para.inspectionParameterId && para.isActive == true) {
              flag = false;
              this.parameterlst.push({ "paramaterParentId": data.paramaterParentId, "maxMarks": data.maxMarks, "remarks": data.remarks, "parameterParentName": data.inspectionParameterName, "inspectionMasterId": data.inspectionMasterId, "effectiveDate": data.effectiveDate, "effectiveToDate": data.effectiveToDate, "isActive": true, "sno": 1, "inspectionParameterId": data.inspectionParameterId, "editing": false });
            }
          });
          if (flag == true && para.isActive == true) {
            this.parameterlst.push({ "paramaterParentId": para.paramaterParentId, "maxMarks": 0, "remarks": "", "parameterParentName": para.inspectionParameterName, "inspectionMasterId": 0, "effectiveDate": this.formatDate(new Date), "effectiveToDate": this.formatDate(new Date), "isActive": true, "sno": 1, "inspectionParameterId": para.inspectionParameterId, "editing": false });
          };
        });
      }
      else {
        this.inparameterslst.forEach(data => {
          if (data.isActive == true) {
            this.parameterlst.push({ "paramaterParentId": data.paramaterParentId, "maxMarks": 0, "remarks": "", "parameterParentName": data.inspectionParameterName, "inspectionMasterId": 0, "effectiveDate": this.formatDate(new Date), "effectiveToDate": this.formatDate(new Date), "isActive": true, "sno": 1, "inspectionParameterId": data.inspectionParameterId, "editing": false });
          };
        });
      }
      console.log(this.parameterlst);
      this.parameterlst.forEach(data => {
        this.totalmaxmarks += data.maxMarks;

      });
      this.backupparameterlst = this.parameterlst;
    });
  }
  Saveinterior() {
    //if (this.submiteffectiveDate == true) {

    var interorcount = 0;
    this.parameterlst.forEach(parameter => {
      parameter.effectiveDate = this.formatDate(this.effectiveDate);
      // parameter.effectiveToDate = this.formatDate(this.effectiveToDate);
      this.masterSrvice.addVehicleInspectionmaster(parameter).subscribe((response: any) => {
        interorcount++;
        if (this.parameterlst.length == interorcount) {
          this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
          this.GetParameters(this.parameterheader);
        }
      });
    });


    //}
  }

  EditInspection(inspection: RagVehicleInspectionmaster) {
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
    this.GetParameterByeffectiveDate();
  }
}
