import { Component, OnInit } from '@angular/core';
import { RagVehicleParameters } from '../../../models/ragvehicleparameters.model'
import { RagVehicleInspectionmaster } from '../../../models/ragvehicleinspectionmaster.model'
import { RagVehicleparametersServices } from '../../../services/ragvehicleparameters.services'
import { RagVehicleinspectionmasterServices } from '../../../services/ragvehicleinspectionmaster.service'
import { MessageService } from 'primeng/api';
@Component({
  selector: 'app-masters-interior',
  templateUrl: './masters-interior.component.html',
  styleUrls: ['./masters-interior.component.css']
})
export class MastersInteriorComponent implements OnInit {
  parameterslst: Array<RagVehicleParameters>;
  interiorlst: RagVehicleInspectionmaster[] = [];
  constructor(private parameterService: RagVehicleparametersServices, private inspectionmasterServices: RagVehicleinspectionmasterServices,private messageService: MessageService) { }

  ngOnInit() {
    this.retrieveinteriorlst();
  }
  retrieveinteriorlst() {
    this.inspectionmasterServices.getallDetailsbyPramaterId(1).subscribe((response: any) => {
      if (response.length > 0) {
        this.interiorlst = response;
        
      }
      else {
        this.staticlinspectionMasterlst();
      }

    });
  }
  Saveinterior() {
    var interorcount = 0;
    this.interiorlst.forEach(interior => {
      this.inspectionmasterServices.addVehicleInspectionmaster(interior).subscribe((response: any) => {
        interorcount++;
        if (this.interiorlst.length == interorcount) {
          this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
        }
      });
    });
  }
  staticlinspectionMasterlst() {
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0, "remarks":"","parameterParentName": "Starting ( Starter Motor)", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":1 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Noise", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":2 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Vibration", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":3 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Steering Play", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":4 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0, "remarks":"","parameterParentName": 'Ball Joints/"U" Joints', "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":5 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Suspension", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true ,"sno":6});
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Battery", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true ,"sno":7});
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0, "remarks":"","parameterParentName": "Battery Charging( alternator)	", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":8 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Service Brake", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":9 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Hand Brake", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":10 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Horn", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true ,"sno":11});
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Wiper Operation", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true ,"sno":12});
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Body Vibration", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":13 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0,"remarks":"", "parameterParentName": "Oil/Fuel Leaks", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true ,"sno":14});
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0, "remarks":"","parameterParentName": "Exahst Smoke", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":15 });
    // this.interiorlst.push({ "paramaterParentId": 1, "maxMarks": 0, "remarks":"","parameterParentName": "Grand Score", "inspectionMasterId": 0, "createDate": new Date(), "isActive": true,"sno":16 });

  }

  formreset(){
    
  }

}
