import { Component, OnInit } from '@angular/core';
import { VehicleRegistrationService } from 'src/app/vehicle/services/vehicleregistration.service';
import { VehicleInsuranceService } from 'src/app/vehicle/services/vehicleinsurance.service';
import { RagVehicleParameters } from '../../../models/ragvehicleparameters.model'
import { RagVehicleInspection, RagVehicleInspectionmodel } from '../../../models/ragvehicleinspection.model'
import { RagVehicleparametersServices } from '../../../services/ragvehicleparameters.services'
import { RagVehicleinspectionmasterServices } from '../../../services/ragvehicleinspectionmaster.service'
import { MessageService } from 'primeng/api';
import { RagInspectionServices } from 'src/app/vehicle/services/raginspection.services';
import { VehicleRegistrationModel } from 'src/app/vehicle/models/vehicleregistration.model';
import { RagVehicleInspectionmaster } from '../../../models/ragvehicleinspectionmaster.model'

@Component({
  selector: 'app-vehicleinspection-interior',
  templateUrl: './vehicleinspection-interior.component.html',
  styleUrls: ['./vehicleinspection-interior.component.css']
})
export class VehicleinspectionInteriorComponent implements OnInit {
  parameterslst: Array<RagVehicleParameters>;
  interiorlst: RagVehicleInspectionmaster[] = [];
  inerorinspectionlst: RagVehicleInspectionmodel[] = [];
  regNolst: Array<VehicleRegistrationModel>; vehicleRegId = 0;
  constructor(private registrationService: VehicleRegistrationService, private ragInspectionService: RagInspectionServices, private messageService: MessageService, private inspectionmasterServices: RagVehicleinspectionmasterServices) { }

  ngOnInit() {
    this.retrieveinteriorlst();
    this.retrieveRegistraiondetails();

  }
  retrieveinteriorlst() {
    this.inspectionmasterServices.getallDetailsbyPramaterId(1).subscribe((response: any) => {
      if (response.length > 0) {
        this.interiorlst = response;
        this.interiorlst.forEach(data => {
          //this.inerorinspectionlst.push({ inspectionId: 0, parameterParentName: data.parameterParentName, inspectionMasterId: data.inspectionMasterId, maxMarks: data.maxMarks, obtained: 0, sno: data.sno, remarks: "",editing:false });

        });
        console.log(this.inerorinspectionlst);
      }

    });
  }
  retrieveRegistraiondetails() {
    this.registrationService.getallNamesVehicleregistrations().subscribe((response: any) => {
      this.regNolst = response;
    });
  }
  GetlstByRegId(){
    // this.inerorinspectionlst=[];
    // this.ragInspectionService.GetInspectionlstByVehicleRegId(1,this.vehicleRegId,"").subscribe((response: any) => {
    //   if (response.length > 0) {
    //     this.inerorinspectionlst=response;
    //     console.log(this.inerorinspectionlst);
    //   }
    //   else{
    //     this.interiorlst.forEach(data => {
    //       //this.inerorinspectionlst.push({ inspectionId: 0, parameterParentName: data.parameterParentName, inspectionMasterId: data.inspectionMasterId, maxMarks: data.maxMarks, obtained: 0, sno: data.sno, remarks: "",editing:false });
    //     });
    //   }

    // });
  }
  Saveinterior() {
    if (this.vehicleRegId != 0) {
      var interorcount = 0;
      this.inerorinspectionlst.forEach(interior => {
        const interiorInspection = new RagVehicleInspection();
        interiorInspection.inspectionId = interior.inspectionId;
        interiorInspection.inspectionMasterId = interior.inspectionMasterId;
        interiorInspection.obtained = interior.obtained;
        interiorInspection.vehicleRegId = this.vehicleRegId;
        interiorInspection.remarks=interior.remarks;
        this.ragInspectionService.addvehicleInspectionRequest(interiorInspection).subscribe((response: any) => {
          interorcount++;
          if (this.inerorinspectionlst.length == interorcount) {
            this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
          }
        });
      });

    } else {
      this.messageService.add({ severity: 'error', summary: 'Please select Bus No', detail: '', sticky: false });
    }
  }
  formreset(){
    
  }
}
