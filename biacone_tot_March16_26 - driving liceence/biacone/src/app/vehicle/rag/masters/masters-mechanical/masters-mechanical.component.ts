import { Component, OnInit } from '@angular/core';
import{RagVehicleParameters}from '../../../models/ragvehicleparameters.model'
import{RagVehicleInspectionmaster} from '../../../models/ragvehicleinspectionmaster.model'
import{RagVehicleparametersServices} from '../../../services/ragvehicleparameters.services'
import{RagVehicleinspectionmasterServices} from '../../../services/ragvehicleinspectionmaster.service'
import { MessageService } from 'primeng/api';


@Component({
  selector: 'app-masters-mechanical',
  templateUrl: './masters-mechanical.component.html',
  styleUrls: ['./masters-mechanical.component.css']
})
export class MastersMechanicalComponent implements OnInit {

  parameterslst: Array<RagVehicleParameters>;
  mechanicallst: RagVehicleInspectionmaster[]=[];
  constructor(private parameterService:RagVehicleparametersServices,private inspectionmasterServices:RagVehicleinspectionmasterServices,private messageService: MessageService) {}


  ngOnInit() {
    this.retrievemechanicallst();
  }
  retrievemechanicallst(){
    this.inspectionmasterServices.getallDetailsbyPramaterId(2).subscribe((response: any) => {
      if(response.length>0 ){
      this.mechanicallst  = response; 
       
    }
      else{
        this.staticlinspectionMasterlst();
      }

  });
  }
  Savemechanical(){
    var count = 0;
    this.mechanicallst.forEach(mechanical => {
      this.inspectionmasterServices.addVehicleInspectionmaster(mechanical).subscribe((response: any) => {
        count++;
        if (this.mechanicallst.length == count) {
          this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
        }
      });
    });
  }
  staticlinspectionMasterlst(){
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Cleanliness","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":1});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Floor Board","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":2});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Floor carpets","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":3});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Seat Cushioning & Covers","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":4});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":'Seat Head Rest',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":5});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Driver's seat belt","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":6});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Passenger seat belts","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":7});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Final Scrore","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":8});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":'Upholstrery /Side panels',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":9});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Sun Visors","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":9});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Air Condition Rear ( Dual AC)","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":10});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Rear view mirror","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":11});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":'Emergency Door',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":12});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Final Score","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":13});
    // this.mechanicallst.push({"paramaterParentId":2,"maxMarks":0,"remarks":"","parameterParentName":"Grand Score","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":14});
    
  }
  formreset(){
    
  }
}
