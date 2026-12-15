import { Component, OnInit } from '@angular/core';
import{RagVehicleParameters}from '../../../models/ragvehicleparameters.model'
import{RagVehicleInspectionmaster} from '../../../models/ragvehicleinspectionmaster.model'
import{RagVehicleparametersServices} from '../../../services/ragvehicleparameters.services'
import{RagVehicleinspectionmasterServices} from '../../../services/ragvehicleinspectionmaster.service'
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-masters-lights',
  templateUrl: './masters-lights.component.html',
  styleUrls: ['./masters-lights.component.css']
})
export class MastersLightsComponent implements OnInit {

  parameterslst: Array<RagVehicleParameters>;
  lightslst: RagVehicleInspectionmaster[]=[];
  constructor(private parameterService:RagVehicleparametersServices,private inspectionmasterServices:RagVehicleinspectionmasterServices,private messageService: MessageService) {}


  ngOnInit() {
    this.retrievelightslst();
  }
  retrievelightslst(){
    this.inspectionmasterServices.getallDetailsbyPramaterId(5).subscribe((response: any) => {
      if(response.length>0  ){
      this.lightslst  = response; 
       
    }
      else{
        this.staticlinspectionMasterlst();
      }

  });
  }
  Savelights(){
    var count = 0;
    this.lightslst.forEach(lights => {
      this.inspectionmasterServices.addVehicleInspectionmaster(lights).subscribe((response: any) => {
        count++;
        if (this.lightslst.length == count) {
          this.messageService.add({ severity: 'success', summary: 'Submitted successfully', detail: '', sticky: false });
        }
      });
    });
  }
  staticlinspectionMasterlst(){
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"Head Lights","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":1});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"left","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":2});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"Right","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":3});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"Signal Lights","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":4});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":'F/R',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":5});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"R/L","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":6});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"Reverse Lights","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":7});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"Left","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":8});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":'Right',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":9});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"Signal Lights","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":10});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"F/R","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":11});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":'R/L',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":12});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"R/R","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":13});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"R/L","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":14});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"Parking Lights","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":15});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":'F/R',"inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":16});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"R/L","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":17});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"R/R","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":18});
    // this.lightslst.push({"paramaterParentId":5,"maxMarks":0,"remarks":"","parameterParentName":"R/L","inspectionMasterId":0,"createDate":new Date(),"isActive"  :true,"sno":19});
    
    
  }
  formreset(){
    
  }
}

