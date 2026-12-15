import { Component, OnInit } from '@angular/core';
import{RagVehicleParameters}from '../../../models/ragvehicleparameters.model'
import{RagVehicleInspectionmaster} from '../../../models/ragvehicleinspectionmaster.model'
import{RagVehicleparametersServices} from '../../../services/ragvehicleparameters.services'
import{RagVehicleinspectionmasterServices} from '../../../services/ragvehicleinspectionmaster.service'
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-masters-mandatory',
  templateUrl: './masters-mandatory.component.html',
  styleUrls: ['./masters-mandatory.component.css']
})
export class MastersMandatoryComponent implements OnInit {

  parameterslst: Array<RagVehicleParameters>;
  mandatorylst: RagVehicleInspectionmaster[]=[];
  constructor(private parameterService:RagVehicleparametersServices,private inspectionmasterServices:RagVehicleinspectionmasterServices,private messageService: MessageService) {}


  ngOnInit() {
    this.retrievemandatorylst();
  }
  retrievemandatorylst(){
    this.inspectionmasterServices.getallDetailsbyPramaterId(6).subscribe((response: any) => {
      if(response.length>0  ){
      this.mandatorylst  = response; 
       
    }
      else{
        this.staticlinspectionMasterlst();
      }

  });
  }
  Savemandatory(){
    var count = 0;
    this.mandatorylst.forEach(mandatory => {
      this.inspectionmasterServices.addVehicleInspectionmaster(mandatory).subscribe((response: any) => {
        count++;
        if (this.mandatorylst.length == count) {
          this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
        }
      });
    });
  }
  staticlinspectionMasterlst(){
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Cleanliness","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":1});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Seat Cushioning & Covers","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":2});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Starting( Starter Motors)","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":3});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Service Brake","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":4});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":'Exhaust Smoke',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":5});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Vehicle Body","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":6});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Lights","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":7});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Tyres","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":8});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":'Windowscreen (Scratches/Cracks)',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":9});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Upholstary / Side panels","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":10});
    // this.mandatorylst.push({"paramaterParentId":6,"maxMarks":0,"remarks":"","parameterParentName":"Grand Score","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":11});
    
  }
  formreset(){
    
  }
}
